package squid_team.project.lotte_chicken_backend.service.processor.internal.order;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import squid_team.project.lotte_chicken_backend.exception.OrderConflictException;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;
import squid_team.project.lotte_chicken_backend.repository.JpaStoresRepository;
import squid_team.project.lotte_chicken_backend.repository.inventory.*;
import squid_team.project.lotte_chicken_backend.repository.menu.*;
import squid_team.project.lotte_chicken_backend.repository.model.JpaEmployee;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.repository.model.inventory.*;
import squid_team.project.lotte_chicken_backend.repository.model.menu.*;
import squid_team.project.lotte_chicken_backend.repository.model.order.*;
import squid_team.project.lotte_chicken_backend.repository.order.*;
import squid_team.project.lotte_chicken_backend.service.OrderService.ItemIn;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IOrderProcessor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Component
@RequiredArgsConstructor
public class DefaultOrderProcessor implements IOrderProcessor {
    private static final BigDecimal MAX_MONEY = new BigDecimal("9999999999.99");
    private final JpaOrdersRepository orders;
    private final JpaPreparationTasksRepository tasks;
    private final JpaStoresRepository stores;
    private final JpaStoreMenuItemsRepository menu;
    private final JpaRecipesRepository recipes;
    private final JpaRecipeItemsRepository recipeItems;
    private final JpaInventoryBatchesRepository batches;
    private final JpaInventoryTransactionsRepository transactions;
    private final squid_team.project.lotte_chicken_backend.repository.payment.JpaPaymentsRepository payments;
    private final squid_team.project.lotte_chicken_backend.repository.payment.JpaRefundsRepository refunds;

    @Override
    public JpaOrder create(JpaEmployee actor, Long customerId, String note, BigDecimal discount, List<ItemIn> input) {
        if (input == null || input.size() > 100)
            throw new IllegalArgumentException("Danh sách món phải có tối đa 100 dòng");
        if (customerId != null && customerId <= 0) throw new IllegalArgumentException("customerId phải > 0");
        var order = new JpaOrder();
        order.setOrderCode("ORD-" + UUID.randomUUID().toString().replace("-", "").toUpperCase(Locale.ROOT));
        order.setStore(stores.findById(actor.getStoreId()).orElseThrow(() -> new ResourceNotFound("Chi nhánh không tồn tại")));
        order.setEmployee(actor);
        order.setCustomerId(customerId);
        order.setNote(note);
        order.setDiscountAmount(money(discount == null ? BigDecimal.ZERO : discount));
        for (var item : input) append(order, item);
        recalculate(order);
        return orders.saveAndFlush(order);
    }

    @Override
    public JpaOrder add(Long id, JpaEmployee actor, ItemIn input) {
        var order = editable(id, actor);
        append(order, input);
        recalculate(order);
        return orders.saveAndFlush(order);
    }

    @Override
    public JpaOrder update(Long id, Long itemId, JpaEmployee actor, Integer quantity, BigDecimal discount) {
        var order = editable(id, actor);
        var item = item(order, itemId);
        item.setQuantity(quantity(quantity));
        if (discount != null) item.setDiscountAmount(money(discount));
        recalculate(order);
        return orders.saveAndFlush(order);
    }

    @Override
    public JpaOrder remove(Long id, Long itemId, JpaEmployee actor) {
        var order = editable(id, actor);
        order.getItems().remove(item(order, itemId));
        // An order discount cannot survive removing the last line.
        if (order.getItems().isEmpty()) order.setDiscountAmount(BigDecimal.ZERO);
        recalculate(order);
        return orders.saveAndFlush(order);
    }

    @Override
    public JpaOrder confirm(Long id, JpaEmployee actor) {
        var order = lock(id, actor);
        if (order.getStatus() == OrderStatus.PENDING_PAYMENT) return order;
        require(order.getStatus() == OrderStatus.DRAFT, "Chỉ xác nhận đơn nháp");
        require(!order.getItems().isEmpty(), "Không thể xác nhận đơn rỗng");
        recalculate(order);
        for (var item : order.getItems()) saleable(order.getStore().getId(), item.getMenuItem().getId());
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        return orders.saveAndFlush(order);
    }

    @Override
    public JpaOrder pay(Long id, JpaEmployee actor, BigDecimal cashReceived) {
        var order = lock(id, actor);
        var cash = money(cashReceived);
        if (order.getPaidAt() != null) {
            require(order.getCashReceived().compareTo(cash) == 0, "Đơn đã thanh toán với số tiền khác");
            return order;
        }
        require(order.getStatus() == OrderStatus.PENDING_PAYMENT, "Cần xác nhận đơn trước khi thanh toán");
        require(!order.getItems().isEmpty(), "Không thể thanh toán đơn rỗng");
        recalculate(order);
        if (cash.compareTo(order.getTotalAmount()) < 0) throw new IllegalArgumentException("Tiền khách đưa chưa đủ");
        var now = LocalDateTime.now();
        var pending = new ArrayList<JpaPreparationTask>();
        for (var item : order.getItems()) {
            saleable(order.getStore().getId(), item.getMenuItem().getId());
            var recipe = recipes.findEffective(item.getMenuItem().getId(), RecipeStatus.ACTIVE, now, PageRequest.of(0, 1))
                    .stream().findFirst().orElseThrow(() -> new OrderConflictException("Món chưa có công thức hiệu lực: " + item.getItemName()));
            var components = recipeItems.findRecipeItems(recipe.getId());
            require(!components.isEmpty(), "Công thức chưa có nguyên liệu: " + item.getItemName());
            var task = new JpaPreparationTask();
            task.setOrderItem(item);
            task.setRecipe(recipe);
            task.setQuantity(item.getQuantity());
            task.setNote(order.getNote());
            for (var component : components) {
                require(component.getIngredient().getStatus() == GeneralStatus.ACTIVE, "Nguyên liệu ngừng hoạt động");
                require(component.getQuantityRequired().signum() > 0, "Định lượng công thức không hợp lệ");
                task.getIngredients().put(component.getIngredient().getId(), component.getQuantityRequired());
            }
            pending.add(task);
        }
        order.setPaidAmount(order.getTotalAmount());
        order.setCashReceived(cash);
        order.setPaidAt(now);
        order.setStatus(OrderStatus.PAID);
        tasks.saveAll(pending);
        return orders.saveAndFlush(order);
    }

    @Override
    public JpaOrder cancel(Long id, JpaEmployee actor, String reason) {
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("Phải nhập lý do hủy đơn");
        var order = lock(id, actor);
        if (order.getStatus() == OrderStatus.CANCELLED) return order;
        requireNoPendingPayment(order);
        require(order.getStatus() == OrderStatus.DRAFT || order.getStatus() == OrderStatus.PENDING_PAYMENT,
                "Chỉ hủy đơn chưa thanh toán; đơn đã thanh toán cần quy trình hoàn tiền");
        order.setCancellationReason(reason.trim());
        order.setStatus(OrderStatus.CANCELLED);
        order.getItems().forEach(x -> x.setPreparationStatus(PreparationStatus.CANCELLED));
        return orders.saveAndFlush(order);
    }

    @Override
    public JpaPreparationTask start(Long id, JpaEmployee actor) {
        var order = taskOrder(id, actor);
        var task = tasks.findById(id).orElseThrow(() -> new ResourceNotFound("Yêu cầu bếp không tồn tại"));
        if (task.getStatus() == PreparationStatus.PREPARING || task.getStatus() == PreparationStatus.COMPLETED)
            return task;
        require(task.getStatus() == PreparationStatus.QUEUED, "Yêu cầu bếp không thể bắt đầu");
        require(!refunds.existsByPaymentOrderIdAndStatus(order.getId(),
                        squid_team.project.lotte_chicken_backend.repository.model.payment.RefundStatus.PENDING),
                "Đơn đang có yêu cầu hoàn tiền, chưa được bắt đầu chế biến");
        require(order.getStatus() == OrderStatus.PAID || order.getStatus() == OrderStatus.PREPARING, "Đơn chưa thanh toán hoặc đã kết thúc");
        require(!task.getIngredients().isEmpty(), "Thiếu định lượng nguyên liệu đã chốt");
        // Stable ingredient/batch ordering serializes competing kitchen and adjustment operations.
        var allocations = new LinkedHashMap<JpaInventoryBatch, BigDecimal>();
        for (var component : new TreeMap<>(task.getIngredients()).entrySet()) {
            var remaining = component.getValue().multiply(BigDecimal.valueOf(task.getQuantity()));
            for (var batch : batches.findAvailable(actor.getStoreId(), component.getKey())) {
                if (batch.getExpiryDate() != null && batch.getExpiryDate().isBefore(LocalDate.now())) continue;
                var take = remaining.min(batch.getRemainingQuantity());
                if (take.signum() > 0) allocations.put(batch, take);
                remaining = remaining.subtract(take);
                if (remaining.signum() == 0) break;
            }
            require(remaining.signum() == 0, "Không đủ tồn kho khả dụng cho nguyên liệu " + component.getKey());
        }
        var transaction = new JpaInventoryTransaction();
        transaction.setStore(order.getStore());
        transaction.setEmployee(actor);
        transaction.setTransactionCode("PREP-" + task.getId());
        transaction.setTransactionType(InventoryTransactionType.PRODUCTION_CONSUMPTION);
        transaction.setReferenceCode(order.getOrderCode());
        transaction.setNote("Xuất nguyên liệu cho yêu cầu bếp " + task.getId());
        for (var allocation : allocations.entrySet()) {
            var batch = allocation.getKey();
            batch.setRemainingQuantity(batch.getRemainingQuantity().subtract(allocation.getValue()));
            var line = new JpaInventoryTransactionItem();
            line.setTransaction(transaction);
            line.setBatch(batch);
            line.setQuantity(allocation.getValue());
            line.setUnitCost(batch.getUnitCost());
            transaction.getItems().add(line);
        }
        transactions.save(transaction);
        task.setEmployee(actor);
        task.setStartedAt(LocalDateTime.now());
        task.setStatus(PreparationStatus.PREPARING);
        task.getOrderItem().setPreparationStatus(PreparationStatus.PREPARING);
        order.setStatus(OrderStatus.PREPARING);
        order.setUpdatedAt(LocalDateTime.now());
        orders.flush();
        return task;
    }

    @Override
    public JpaPreparationTask complete(Long id, JpaEmployee actor) {
        var order = taskOrder(id, actor);
        var task = tasks.findById(id).orElseThrow(() -> new ResourceNotFound("Yêu cầu bếp không tồn tại"));
        if (task.getStatus() == PreparationStatus.COMPLETED) return task;
        require(task.getStatus() == PreparationStatus.PREPARING && order.getStatus() == OrderStatus.PREPARING,
                "Chỉ hoàn thành yêu cầu đang chế biến");
        task.setCompletedAt(LocalDateTime.now());
        task.setStatus(PreparationStatus.COMPLETED);
        task.getOrderItem().setPreparationStatus(PreparationStatus.COMPLETED);
        if (order.getItems().stream().allMatch(x -> x.getPreparationStatus() == PreparationStatus.COMPLETED))
            order.setStatus(OrderStatus.COMPLETED);
        order.setUpdatedAt(LocalDateTime.now());
        orders.flush();
        return task;
    }

    private JpaOrder taskOrder(Long id, JpaEmployee actor) {
        var orderId = tasks.findOrderId(id, actor.getStoreId())
                .orElseThrow(() -> new ResourceNotFound("Yêu cầu bếp không tồn tại tại chi nhánh"));
        // Lock the aggregate before loading its tasks: two completed lines cannot miss each other.
        return lock(orderId, actor);
    }

    private JpaOrder lock(Long id, JpaEmployee actor) {
        return orders.lockById(id, actor.getStoreId())
                .orElseThrow(() -> new ResourceNotFound("Đơn hàng không tồn tại tại chi nhánh"));
    }

    private JpaOrder editable(Long id, JpaEmployee actor) {
        var order = lock(id, actor);
        requireNoPendingPayment(order);
        require(order.getStatus() == OrderStatus.DRAFT || order.getStatus() == OrderStatus.PENDING_PAYMENT,
                "Không được sửa đơn đã thanh toán hoặc đã hủy");
        order.setStatus(OrderStatus.DRAFT);
        return order;
    }

    private void requireNoPendingPayment(JpaOrder order) {
        require(!payments.existsByOrderIdAndStatusIn(order.getId(), java.util.List.of(
                        squid_team.project.lotte_chicken_backend.repository.model.payment.PaymentStatus.PENDING)),
                "Phải hủy thanh toán đang chờ trước khi sửa hoặc hủy đơn");
    }

    private JpaOrderItem item(JpaOrder order, Long itemId) {
        return order.getItems().stream().filter(x -> Objects.equals(x.getId(), itemId)).findFirst()
                .orElseThrow(() -> new ResourceNotFound("Món không thuộc đơn hàng"));
    }

    private JpaStoreMenuItem saleable(Long storeId, Long menuItemId) {
        if (menuItemId == null || menuItemId <= 0) throw new IllegalArgumentException("menuItemId phải > 0");
        var configured = menu.findByStoreIdAndMenuItemId(storeId, menuItemId)
                .orElseThrow(() -> new ResourceNotFound("Món chưa được cấu hình tại chi nhánh"));
        require(Boolean.TRUE.equals(configured.getIsAvailable()) && configured.getStore().getStatus() == GeneralStatus.ACTIVE
                && configured.getMenuItem().getStatus() == GeneralStatus.ACTIVE
                && configured.getMenuItem().getCategory().getStatus() == GeneralStatus.ACTIVE, "Món hiện không bán tại chi nhánh");
        return configured;
    }

    private void append(JpaOrder order, ItemIn input) {
        if (input == null) throw new IllegalArgumentException("Dòng món không được null");
        if (order.getItems().size() >= 100) throw new IllegalArgumentException("Mỗi đơn có tối đa 100 dòng món");
        var configured = saleable(order.getStore().getId(), input.menuItemId());
        var item = new JpaOrderItem();
        item.setOrder(order);
        item.setMenuItem(configured.getMenuItem());
        item.setItemName(configured.getMenuItem().getName());
        item.setUnitPrice(money(configured.getSellingPrice()));
        item.setQuantity(quantity(input.quantity()));
        item.setDiscountAmount(money(input.discountAmount() == null ? BigDecimal.ZERO : input.discountAmount()));
        order.getItems().add(item);
    }

    private void recalculate(JpaOrder order) {
        var subtotal = BigDecimal.ZERO;
        for (var item : order.getItems()) {
            var gross = money(item.getUnitPrice().multiply(BigDecimal.valueOf(quantity(item.getQuantity()))));
            var discount = money(item.getDiscountAmount());
            if (discount.compareTo(gross) > 0) throw new IllegalArgumentException("Giảm giá món vượt thành tiền");
            item.setSubtotal(gross.subtract(discount));
            subtotal = money(subtotal.add(item.getSubtotal()));
        }
        if (order.getDiscountAmount().compareTo(subtotal) > 0)
            throw new IllegalArgumentException("Giảm giá đơn vượt tổng tiền sau giảm giá món");
        order.setSubtotal(subtotal);
        order.setTotalAmount(subtotal.subtract(order.getDiscountAmount()));
        order.setUpdatedAt(LocalDateTime.now());
    }

    private static int quantity(Integer quantity) {
        if (quantity == null || quantity < 1 || quantity > 9999)
            throw new IllegalArgumentException("Số lượng phải từ 1 đến 9999");
        return quantity;
    }

    private static BigDecimal money(BigDecimal amount) {
        if (amount == null || amount.signum() < 0 || amount.compareTo(MAX_MONEY) > 0)
            throw new IllegalArgumentException("Số tiền phải từ 0 đến 9999999999.99");
        try {
            return amount.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Số tiền có tối đa 2 chữ số thập phân");
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new OrderConflictException(message);
    }
}
