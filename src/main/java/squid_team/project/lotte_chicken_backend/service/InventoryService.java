package squid_team.project.lotte_chicken_backend.service;

import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaIngredient;
import squid_team.project.lotte_chicken_backend.repository.model.inventory.JpaInventoryTransaction;
import squid_team.project.lotte_chicken_backend.repository.model.inventory.InventoryTransactionType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IInventoryProvider;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IInventoryProcessor;

import java.math.*;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryService {
    private final IInventoryProvider provider;
    private final IInventoryProcessor processor;

    @Transactional
    public void adjust(Long storeId, Long ingredientId, BigDecimal qty, boolean increase, String note, Long employeeId) {
        processor.adjust(storeId, ingredientId, qty, increase, note, employeeId);
    }

    public List<InventoryData> inventory(Long storeId, Long ingredientId) {
        provider.requireStore(storeId);
        return provider.ingredients(ingredientId).stream().map(i -> {
            var q = provider.remaining(storeId, i.getId());
            return InventoryData.of(storeId, i, q);
        }).toList();
    }

    public Page<TransactionData> transactions(Long storeId, Pageable p) {
        return provider.transactions(storeId, p).map(TransactionData::of);
    }

    public record InventoryData(Long storeId, Long ingredientId, String ingredientCode, String ingredientName,
                                BigDecimal quantity, BigDecimal minimumStock, boolean lowStock) {
        static InventoryData of(Long sid, JpaIngredient i, BigDecimal q) {
            return new InventoryData(sid, i.getId(), i.getIngredientCode(), i.getName(), q, i.getMinimumStock(), q.compareTo(i.getMinimumStock()) <= 0);
        }
    }

    public record TransactionData(Long id, Long storeId, String transactionCode,
                                  InventoryTransactionType transactionType, String referenceCode, String note,
                                  LocalDateTime createdAt) {
        static TransactionData of(JpaInventoryTransaction x) {
            return new TransactionData(x.getId(), x.getStore().getId(), x.getTransactionCode(), x.getTransactionType(), x.getReferenceCode(), x.getNote(), x.getCreatedAt());
        }
    }
}

