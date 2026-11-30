package squid_team.project.lotte_chicken_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.repository.model.menu.*;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IRecipeProvider;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IRecipeProcessor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecipeCrudService {
    private final IRecipeProvider provider;
    private final IRecipeProcessor processor;

    @Transactional
    public RecipeData create(Long menuItemId, Integer version, RecipeStatus status, LocalDateTime from, LocalDateTime to, List<RecipeIn> input) {
        return toData(processor.create(menuItemId, version, status, from, to, input));
    }

    @Transactional
    public RecipeData update(Long id, RecipeStatus status, LocalDateTime from, LocalDateTime to, List<RecipeIn> input) {
        return toData(processor.update(id, status, from, to, input));
    }

    public Page<RecipeData> list(Pageable pageable) {
        return provider.findAll(pageable).map(this::toData);
    }

    public RecipeData get(Long id) {
        return toData(provider.getById(id));
    }

    public RecipeData menuRecipe(Long menuItemId) {
        return toData(provider.findEffective(menuItemId));
    }

    private RecipeData toData(JpaRecipe r) {
        return new RecipeData(r.getId(), r.getMenuItem().getId(), r.getMenuItem().getName(), r.getVersion(), r.getStatus(), r.getEffectiveFrom(), r.getEffectiveTo(), r.getCreatedAt(), provider.getItems(r.getId()).stream().map(RecipeItemData::of).toList());
    }

    public record RecipeIn(Long ingredientId, BigDecimal quantity, String note) {
    }

    public record RecipeData(Long id, Long menuItemId, String menuItemName, Integer version, RecipeStatus status,
                             LocalDateTime effectiveFrom, LocalDateTime effectiveTo, LocalDateTime createdAt,
                             List<RecipeItemData> items) {
    }

    public record RecipeItemData(Long ingredientId, String ingredientCode, String ingredientName, Long baseUnitId,
                                 String unitCode, String unitName, String unitType, BigDecimal quantityRequired,
                                 String note) {
        static RecipeItemData of(JpaRecipeItem x) {
            var i = x.getIngredient();
            var u = i.getBaseUnit();
            return new RecipeItemData(i.getId(), i.getIngredientCode(), i.getName(), u.getId(), u.getUnitCode(), u.getName(), u.getUnitType(), x.getQuantityRequired(), x.getNote());
        }
    }
}
