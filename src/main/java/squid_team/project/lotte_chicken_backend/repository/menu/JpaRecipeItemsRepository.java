package squid_team.project.lotte_chicken_backend.repository.menu;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import squid_team.project.lotte_chicken_backend.repository.model.menu.*;

import java.util.List;

public interface JpaRecipeItemsRepository extends JpaRepository<JpaRecipeItem, RecipeItemId> {
    @Query("""
            select ri from JpaRecipeItem ri join fetch ri.ingredient i join fetch i.baseUnit
            where ri.recipe.id = :recipeId order by i.id
            """)
    List<JpaRecipeItem> findRecipeItems(@Param("recipeId") Long recipeId);
}

