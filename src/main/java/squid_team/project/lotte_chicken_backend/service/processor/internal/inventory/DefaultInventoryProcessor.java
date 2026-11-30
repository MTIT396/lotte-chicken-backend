package squid_team.project.lotte_chicken_backend.service.processor.internal.inventory;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import squid_team.project.lotte_chicken_backend.repository.JpaEmployeesRepository;
import squid_team.project.lotte_chicken_backend.repository.JpaStoresRepository;
import squid_team.project.lotte_chicken_backend.repository.inventory.*;
import squid_team.project.lotte_chicken_backend.repository.model.inventory.*;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IInventoryProcessor;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;

import java.math.*;
import java.time.*;
import java.util.*;

@Component
@RequiredArgsConstructor
public class DefaultInventoryProcessor implements IInventoryProcessor {
    private final JpaInventoryBatchesRepository batches;
    private final JpaInventoryTransactionsRepository txs;
    private final JpaInventoryTransactionItemsRepository txItems;
    private final JpaIngredientsRepository ingredients;
    private final JpaStoresRepository stores;
    private final JpaEmployeesRepository employees;

    public void adjust(Long sid, Long iid, BigDecimal qty, boolean inc, String note, Long eid) {
        var s = stores.findById(sid).orElseThrow(() -> new ResourceNotFound("Chi nhánh không tồn tại"));
        var ing = ingredients.findById(iid).orElseThrow(() -> new ResourceNotFound("Nguyên liệu không tồn tại"));
        var emp = employees.findById(eid).orElseThrow(() -> new ResourceNotFound("Nhân viên không tồn tại"));
        var tx = new JpaInventoryTransaction();
        tx.setStore(s);
        tx.setEmployee(emp);
        tx.setTransactionCode("ADJ-" + UUID.randomUUID());
        tx.setTransactionType(inc ? InventoryTransactionType.ADJUSTMENT_IN : InventoryTransactionType.ADJUSTMENT_OUT);
        tx.setNote(note);
        tx = txs.save(tx);
        if (inc) {
            var b = new JpaInventoryBatch();
            b.setStore(s);
            b.setIngredient(ing);
            b.setBatchCode(tx.getTransactionCode());
            b.setReceivedQuantity(qty);
            b.setRemainingQuantity(qty);
            b.setUnitCost(BigDecimal.ZERO);
            b.setReceivedAt(LocalDateTime.now());
            batches.save(b);
            var i = new JpaInventoryTransactionItem();
            i.setTransaction(tx);
            i.setBatch(b);
            i.setQuantity(qty);
            i.setUnitCost(BigDecimal.ZERO);
            txItems.save(i);
        } else {
            var remain = qty;
            for (var b : batches.findAvailable(sid, iid)) {
                if (remain.signum() == 0) break;
                var take = remain.min(b.getRemainingQuantity());
                b.setRemainingQuantity(b.getRemainingQuantity().subtract(take));
                batches.save(b);
                var i = new JpaInventoryTransactionItem();
                i.setTransaction(tx);
                i.setBatch(b);
                i.setQuantity(take);
                i.setUnitCost(b.getUnitCost());
                i.setNote(note);
                txItems.save(i);
                remain = remain.subtract(take);
            }
            if (remain.signum() > 0) throw new IllegalArgumentException("Tồn kho không đủ, không thể để tồn kho âm");
        }
    }
}
