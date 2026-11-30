package squid_team.project.lotte_chicken_backend.repository.model.menu;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "recipe_items")
@Getter
@Setter
public class JpaRecipeItem {
    @EmbeddedId
    private RecipeItemId id;
    @MapsId("recipeId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipe_id", nullable = false)
    private JpaRecipe recipe;
    @MapsId("ingredientId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ingredient_id", nullable = false)
    private JpaIngredient ingredient;
    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantityRequired;
    @Column(length = 255)
    private String note;
}

