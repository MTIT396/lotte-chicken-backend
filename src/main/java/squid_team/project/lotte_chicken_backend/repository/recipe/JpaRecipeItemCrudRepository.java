package squid_team.project.lotte_chicken_backend.repository.recipe;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaRecipeItem;

public interface JpaRecipeItemCrudRepository extends JpaRepository<JpaRecipeItem, squid_team.project.lotte_chicken_backend.repository.model.menu.RecipeItemId> {
    @Modifying
    @Query("delete from JpaRecipeItem x where x.recipe.id = :recipeId")
    void deleteByRecipeId(@Param("recipeId") Long recipeId);

    @Query("select x from JpaRecipeItem x join fetch x.ingredient i join fetch i.baseUnit where x.recipe.id = :recipeId order by i.id")
    java.util.List<JpaRecipeItem> findByRecipeId(@Param("recipeId") Long recipeId);
}

