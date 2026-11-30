package squid_team.project.lotte_chicken_backend.service.provider.internal.inventory;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Component;
import squid_team.project.lotte_chicken_backend.repository.JpaStoresRepository;
import squid_team.project.lotte_chicken_backend.repository.inventory.*;
import squid_team.project.lotte_chicken_backend.repository.model.inventory.JpaInventoryTransaction;
import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaIngredient;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IInventoryProvider;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;

import java.math.BigDecimal;
import java.util.*;

@Component
@RequiredArgsConstructor
public class DefaultInventoryProvider implements IInventoryProvider {
    private final JpaInventoryBatchesRepository batches;
    private final JpaIngredientsRepository ingredients;
    private final JpaInventoryTransactionsRepository transactions;
    private final JpaStoresRepository stores;

    public List<JpaIngredient> ingredients(Long id) {
        if (id == null) return ingredients.findAll();
        return ingredients.findById(id).map(List::of).orElseThrow(() -> new ResourceNotFound("Nguyên liệu không tồn tại"));
    }

    public BigDecimal remaining(Long storeId, Long ingredientId) {
        return batches.sumRemaining(storeId, ingredientId);
    }

    public void requireStore(Long id) {
        stores.findById(id).orElseThrow(() -> new ResourceNotFound("Chi nhánh không tồn tại"));
    }

    public Page<JpaInventoryTransaction> transactions(Long storeId, Pageable p) {
        requireStore(storeId);
        return transactions.findByStoreId(storeId, p);
    }
}
