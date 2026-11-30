package squid_team.project.lotte_chicken_backend.service;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaStoreMenuItem;
import squid_team.project.lotte_chicken_backend.repository.model.order.*;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IOrderProcessor;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IOrderProvider;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {
    private final IOrderProvider provider;
    private final IOrderProcessor processor;
    private final squid_team.project.lotte_chicken_backend.service.processor.internal.IPaymentProcessor payments;

    public List<MenuData> menu(Long employeeId) {
        var actor = provider.actor(employeeId, "POS_MENU_VIEW");
        return provider.menu(actor.getStoreId()).stream().map(MenuData::of).toList();
    }

    @Transactional
    public OrderData create(Long employeeId, Long customerId, String note, BigDecimal discount, List<ItemIn> items) {
        return OrderData.of(processor.create(provider.actor(employeeId, "ORDER_CREATE"), customerId, note, discount, items));
    }

    public Page<OrderData> list(Long employeeId, OrderStatus status, String orderCode, Pageable pageable) {
        var actor = provider.actor(employeeId, "ORDER_VIEW");
        return provider.list(actor.getStoreId(), status, orderCode, pageable).map(OrderData::of);
    }

    public OrderData get(Long id, Long employeeId) {
        var actor = provider.actor(employeeId, "ORDER_VIEW");
        return OrderData.of(provider.get(id, actor.getStoreId()));
    }

    public ReceiptData receipt(Long id, Long employeeId) {
        var actor = provider.actor(employeeId, "ORDER_VIEW");
        var order = provider.get(id, actor.getStoreId());
        if (order.getPaidAt() == null) throw new IllegalArgumentException("Đơn chưa thanh toán, chưa có hóa đơn");
        return new ReceiptData(OrderData.of(order), order.getStore().getName(), order.getStore().getAddress(),
                order.getStore().getPhone(), order.getEmployee().getFullName(),
                order.getCashReceived().subtract(order.getPaidAmount()));
    }

    @Transactional
    public OrderData add(Long id, Long employeeId, ItemIn item) {
        return OrderData.of(processor.add(id, provider.actor(employeeId, "ORDER_UPDATE"), item));
    }

    @Transactional
    public OrderData update(Long id, Long itemId, Long employeeId, Integer quantity, BigDecimal discount) {
        return OrderData.of(processor.update(id, itemId, provider.actor(employeeId, "ORDER_UPDATE"), quantity, discount));
    }

    @Transactional
    public OrderData remove(Long id, Long itemId, Long employeeId) {
        return OrderData.of(processor.remove(id, itemId, provider.actor(employeeId, "ORDER_UPDATE")));
    }

    @Transactional
    public OrderData confirm(Long id, Long employeeId) {
        return OrderData.of(processor.confirm(id, provider.actor(employeeId, "ORDER_UPDATE")));
    }

    @Transactional
    public OrderData pay(Long id, Long employeeId, BigDecimal cashReceived) {
        return OrderData.of(payments.cashCheckout(id, cashReceived, provider.actor(employeeId, "ORDER_PAY")));
    }

    @Transactional
    public OrderData cancel(Long id, Long employeeId, String reason) {
        return OrderData.of(processor.cancel(id, provider.actor(employeeId, "ORDER_CANCEL"), reason));
    }

    public Page<TaskData> tasks(Long employeeId, PreparationStatus status, Pageable pageable) {
        var actor = provider.actor(employeeId, "KITCHEN_VIEW");
        return provider.tasks(actor.getStoreId(), status, pageable).map(TaskData::of);
    }

    @Transactional
    public TaskData start(Long id, Long employeeId) {
        return TaskData.of(processor.start(id, provider.actor(employeeId, "KITCHEN_UPDATE")));
    }

    @Transactional
    public TaskData complete(Long id, Long employeeId) {
        return TaskData.of(processor.complete(id, provider.actor(employeeId, "KITCHEN_UPDATE")));
    }

    public record ItemIn(Long menuItemId, Integer quantity, BigDecimal discountAmount) {
    }

    public record MenuData(Long menuItemId, String itemCode, String name, Long categoryId, String categoryName,
                           String imageUrl, BigDecimal sellingPrice) {
        static MenuData of(JpaStoreMenuItem x) {
            var m = x.getMenuItem();
            return new MenuData(m.getId(), m.getItemCode(), m.getName(), m.getCategory().getId(),
                    m.getCategory().getName(), m.getImageUrl(), x.getSellingPrice());
        }
    }

    public record OrderData(Long id, String orderCode, Long storeId, Long employeeId, Long customerId,
                            BigDecimal subtotal, BigDecimal discountAmount, BigDecimal totalAmount,
                            BigDecimal paidAmount, BigDecimal cashReceived, BigDecimal refundedAmount,
                            OrderStatus status, String note,
                            String cancellationReason, LocalDateTime paidAt, LocalDateTime createdAt,
                            LocalDateTime updatedAt, List<ItemData> items) {
        static OrderData of(JpaOrder x) {
            return new OrderData(x.getId(), x.getOrderCode(), x.getStore().getId(), x.getEmployee().getId(),
                    x.getCustomerId(), x.getSubtotal(), x.getDiscountAmount(), x.getTotalAmount(), x.getPaidAmount(),
                    x.getCashReceived(), x.getRefundedAmount(), x.getStatus(), x.getNote(), x.getCancellationReason(), x.getPaidAt(),
                    x.getCreatedAt(), x.getUpdatedAt(), x.getItems().stream().map(ItemData::of).toList());
        }
    }

    @Schema(name = "OrderItemData")
    public record ItemData(Long id, Long menuItemId, String itemName, BigDecimal unitPrice, Integer quantity,
                           BigDecimal discountAmount, BigDecimal subtotal, PreparationStatus preparationStatus) {
        static ItemData of(JpaOrderItem x) {
            return new ItemData(x.getId(), x.getMenuItem().getId(), x.getItemName(), x.getUnitPrice(), x.getQuantity(),
                    x.getDiscountAmount(), x.getSubtotal(), x.getPreparationStatus());
        }
    }

    public record TaskData(Long id, Long orderId, String orderCode, Long orderItemId, String itemName,
                           Long recipeId, Long employeeId, Integer quantity, PreparationStatus status,
                           LocalDateTime startedAt, LocalDateTime completedAt, LocalDateTime createdAt, String note) {
        static TaskData of(JpaPreparationTask x) {
            var item = x.getOrderItem();
            return new TaskData(x.getId(), item.getOrder().getId(), item.getOrder().getOrderCode(), item.getId(),
                    item.getItemName(), x.getRecipe().getId(), x.getEmployee() == null ? null : x.getEmployee().getId(),
                    x.getQuantity(), x.getStatus(), x.getStartedAt(), x.getCompletedAt(), x.getCreatedAt(), x.getNote());
        }
    }

    public record ReceiptData(OrderData order, String storeName, String storeAddress, String storePhone,
                              String cashierName, BigDecimal changeAmount) {
    }
}

