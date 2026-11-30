package squid_team.project.lotte_chicken_backend.service.processor.internal;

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

public interface IRecipeProcessor {
    JpaRecipe create(Long menuItemId, Integer version, RecipeStatus status, LocalDateTime from, LocalDateTime to, List<squid_team.project.lotte_chicken_backend.service.RecipeCrudService.RecipeIn> input);

    JpaRecipe update(Long id, RecipeStatus status, LocalDateTime from, LocalDateTime to, List<squid_team.project.lotte_chicken_backend.service.RecipeCrudService.RecipeIn> input);
}
