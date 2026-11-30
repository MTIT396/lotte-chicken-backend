package squid_team.project.lotte_chicken_backend.repository.model.menu;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class RecipeItemId implements Serializable {
    @Column(name = "recipe_id")
    private Long recipeId;
    @Column(name = "ingredient_id")
    private Long ingredientId;
}

