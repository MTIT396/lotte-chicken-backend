package squid_team.project.lotte_chicken_backend.service.processor.internal.recipe;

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

import java.time.LocalDateTime;
import java.util.*;

import squid_team.project.lotte_chicken_backend.service.RecipeCrudService.RecipeIn;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IRecipeProcessor;

@Component
@RequiredArgsConstructor
public class DefaultRecipeProcessor implements IRecipeProcessor {
    private final JpaRecipeCrudRepository recipes;
    private final JpaRecipeItemCrudRepository items;
    private final JpaMenuItemsRepository menuItems;
    private final JpaIngredientsRepository ingredients;
    private final squid_team.project.lotte_chicken_backend.service.provider.internal.IRecipeProvider provider;

    public JpaRecipe create(Long menuItemId, Integer version, RecipeStatus status, LocalDateTime from, LocalDateTime to, List<RecipeIn> input) {
        if (from != null && to != null && !to.isAfter(from))
            throw new IllegalArgumentException("Khoảng hiệu lực không hợp lệ");
        if (recipes.existsByMenuItemIdAndVersion(menuItemId, version))
            throw new DuplicateDataException("Version công thức đã tồn tại");
        var m = menuItems.findById(menuItemId).orElseThrow(() -> new ResourceNotFound("Món ăn không tồn tại"));
        var r = new JpaRecipe();
        r.setMenuItem(m);
        r.setVersion(version);
        r.setStatus(status);
        r.setEffectiveFrom(from);
        r.setEffectiveTo(to);
        recipes.save(r);
        saveItems(r, input);
        return r;
    }

    public JpaRecipe update(Long id, RecipeStatus status, LocalDateTime from, LocalDateTime to, List<RecipeIn> input) {
        var r = provider.getById(id);
        if (from != null && to != null && !to.isAfter(from))
            throw new IllegalArgumentException("Khoảng hiệu lực không hợp lệ");
        r.setStatus(status);
        r.setEffectiveFrom(from);
        r.setEffectiveTo(to);
        items.deleteByRecipeId(id);
        saveItems(r, input);
        return r;
    }

    private void saveItems(JpaRecipe r, List<RecipeIn> input) {
        var seen = new HashSet<Long>();
        for (var in : input) {
            if (!seen.add(in.ingredientId()))
                throw new IllegalArgumentException("Nguyên liệu trong công thức bị trùng");
            var i = ingredients.findById(in.ingredientId()).orElseThrow(() -> new ResourceNotFound("Nguyên liệu không tồn tại"));
            var x = new JpaRecipeItem();
            x.setId(new RecipeItemId(r.getId(), i.getId()));
            x.setRecipe(r);
            x.setIngredient(i);
            x.setQuantityRequired(in.quantity());
            x.setNote(in.note());
            items.save(x);
        }
    }
}
