package squid_team.project.lotte_chicken_backend.service.processor.internal.purchase;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.exception.*;
import squid_team.project.lotte_chicken_backend.repository.*;
import squid_team.project.lotte_chicken_backend.repository.inventory.*;
import squid_team.project.lotte_chicken_backend.repository.supplier.*;
import squid_team.project.lotte_chicken_backend.repository.recipe.*;
import squid_team.project.lotte_chicken_backend.repository.menu.*;
import squid_team.project.lotte_chicken_backend.repository.model.*;
import squid_team.project.lotte_chicken_backend.repository.model.menu.*;
import squid_team.project.lotte_chicken_backend.repository.model.inventory.*;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import squid_team.project.lotte_chicken_backend.service.PurchaseOrderService.ItemIn;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IPurchaseOrderProcessor;

@Component
@RequiredArgsConstructor
public class DefaultPurchaseOrderProcessor implements IPurchaseOrderProcessor {
    private final JpaPurchaseOrdersRepository orders;
    private final JpaSuppliersRepository suppliers;
    private final JpaStoresRepository stores;
    private final JpaEmployeesRepository employees;
    private final JpaIngredientsRepository ingredients;
    private final JpaInventoryBatchesRepository batches;
    private final JpaInventoryTransactionsRepository txs;
    private final JpaInventoryTransactionItemsRepository txItems;
    private final squid_team.project.lotte_chicken_backend.service.provider.internal.IPurchaseOrderProvider provider;

    public JpaPurchaseOrder create(Long storeId, Long supplierId, Long employeeId, String note, List<ItemIn> input) {
        var s = stores.findById(storeId).orElseThrow(() -> new ResourceNotFound("Chi nhánh không tồn tại"));
        var sup = suppliers.findById(supplierId).orElseThrow(() -> new ResourceNotFound("Nhà cung cấp không tồn tại"));
        var e = employees.findById(employeeId).orElseThrow(() -> new ResourceNotFound("Nhân viên không tồn tại"));
        var o = new JpaPurchaseOrder();
        o.setPurchaseCode("PO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        o.setStore(s);
        o.setSupplier(sup);
        o.setEmployee(e);
        o.setStatus(PurchaseOrderStatus.DRAFT);
        o.setNote(note);
        o.setOrderedAt(LocalDateTime.now());
        o.setTotalAmount(BigDecimal.ZERO);
        var seen = new HashSet<Long>();
        var total = BigDecimal.ZERO;
        for (var in : input) {
            if (!seen.add(in.ingredientId()))
                throw new IllegalArgumentException("Mỗi nguyên liệu chỉ được xuất hiện một lần");
            var i = ingredients.findById(in.ingredientId()).orElseThrow(() -> new ResourceNotFound("Nguyên liệu không tồn tại"));
            var x = new JpaPurchaseOrderItem();
            x.setPurchaseOrder(o);
            x.setIngredient(i);
            x.setOrderedQuantity(in.quantity());
            x.setReceivedQuantity(BigDecimal.ZERO);
            x.setUnitCost(in.cost());
            x.setSubtotal(in.quantity().multiply(in.cost()));
            o.getItems().add(x);
            total = total.add(x.getSubtotal());
        }
        o.setTotalAmount(total);
        return orders.save(o);
    }

    public JpaPurchaseOrder receive(Long id) {
        var o = provider.getById(id);
        if (o.getStatus() == PurchaseOrderStatus.RECEIVED || o.getStatus() == PurchaseOrderStatus.CANCELLED)
            throw new IllegalArgumentException("Phiếu nhập không thể nhận hàng");
        var tx = new JpaInventoryTransaction();
        tx.setStore(o.getStore());
        tx.setEmployee(o.getEmployee());
        tx.setPurchaseOrder(o);
        tx.setTransactionCode("GRN-" + o.getPurchaseCode());
        tx.setTransactionType(InventoryTransactionType.PURCHASE_RECEIPT);
        tx.setReferenceCode(o.getPurchaseCode());
        txs.save(tx);
        for (var x : o.getItems()) {
            var remaining = x.getOrderedQuantity().subtract(x.getReceivedQuantity());
            if (remaining.signum() <= 0) continue;
            var b = new JpaInventoryBatch();
            b.setStore(o.getStore());
            b.setIngredient(x.getIngredient());
            b.setPurchaseOrderItem(x);
            b.setBatchCode(o.getPurchaseCode() + "-" + x.getIngredient().getIngredientCode());
            b.setReceivedQuantity(remaining);
            b.setRemainingQuantity(remaining);
            b.setUnitCost(x.getUnitCost());
            b.setReceivedAt(LocalDateTime.now());
            batches.save(b);
            x.setReceivedQuantity(x.getOrderedQuantity());
            var ti = new JpaInventoryTransactionItem();
            ti.setTransaction(tx);
            ti.setBatch(b);
            ti.setQuantity(remaining);
            ti.setUnitCost(x.getUnitCost());
            txItems.save(ti);
        }
        o.setReceivedAt(LocalDateTime.now());
        o.setStatus(PurchaseOrderStatus.RECEIVED);
        return orders.save(o);
    }
}
