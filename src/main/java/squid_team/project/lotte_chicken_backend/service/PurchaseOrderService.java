package squid_team.project.lotte_chicken_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.repository.model.inventory.*;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IPurchaseOrderProvider;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IPurchaseOrderProcessor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseOrderService {
    private final IPurchaseOrderProvider provider;
    private final IPurchaseOrderProcessor processor;

    @Transactional
    public OrderData create(Long storeId, Long supplierId, Long employeeId, String note, List<ItemIn> input) {
        return OrderData.of(processor.create(storeId, supplierId, employeeId, note, input));
    }

    public Page<OrderData> list(Pageable pageable) {
        return provider.findAll(pageable).map(OrderData::of);
    }

    public OrderData get(Long id) {
        return OrderData.of(provider.getById(id));
    }

    @Transactional
    public OrderData receive(Long id) {
        return OrderData.of(processor.receive(id));
    }

    public record ItemIn(Long ingredientId, BigDecimal quantity, BigDecimal cost) {
    }

    @io.swagger.v3.oas.annotations.media.Schema(name = "PurchaseOrderData")
    public record OrderData(Long id, String purchaseCode, Long storeId, Long supplierId, Long employeeId,
                            PurchaseOrderStatus status, BigDecimal totalAmount, String note, LocalDateTime orderedAt,
                            LocalDateTime receivedAt, List<ItemData> items) {
        static OrderData of(JpaPurchaseOrder x) {
            return new OrderData(x.getId(), x.getPurchaseCode(), x.getStore().getId(), x.getSupplier().getId(), x.getEmployee().getId(), x.getStatus(), x.getTotalAmount(), x.getNote(), x.getOrderedAt(), x.getReceivedAt(), x.getItems().stream().map(ItemData::of).toList());
        }
    }

    @io.swagger.v3.oas.annotations.media.Schema(name = "PurchaseOrderItemData")
    public record ItemData(Long ingredientId, String ingredientCode, String ingredientName, BigDecimal orderedQuantity,
                           BigDecimal receivedQuantity, BigDecimal unitCost, BigDecimal subtotal) {
        static ItemData of(JpaPurchaseOrderItem x) {
            return new ItemData(x.getIngredient().getId(), x.getIngredient().getIngredientCode(), x.getIngredient().getName(), x.getOrderedQuantity(), x.getReceivedQuantity(), x.getUnitCost(), x.getSubtotal());
        }
    }
}


