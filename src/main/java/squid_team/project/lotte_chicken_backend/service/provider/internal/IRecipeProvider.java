package squid_team.project.lotte_chicken_backend.service.provider.internal;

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

import java.util.*;

public interface IRecipeProvider {
    Page<JpaRecipe> findAll(Pageable pageable);

    JpaRecipe getById(Long id);

    JpaRecipe findEffective(Long menuItemId);

    List<JpaRecipeItem> getItems(Long recipeId);
}
