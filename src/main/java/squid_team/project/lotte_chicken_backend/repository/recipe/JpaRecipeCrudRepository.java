package squid_team.project.lotte_chicken_backend.repository.recipe;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaRecipe;
import squid_team.project.lotte_chicken_backend.repository.model.menu.RecipeStatus;

public interface JpaRecipeCrudRepository extends JpaRepository<JpaRecipe, Long> {
    boolean existsByMenuItemIdAndVersion(Long menuItemId, Integer version);

    @Query("select r from JpaRecipe r where r.menuItem.id = :menuItemId and r.status = :status and (r.effectiveFrom is null or r.effectiveFrom <= :now) and (r.effectiveTo is null or r.effectiveTo > :now) order by r.version desc, r.id desc")
    List<JpaRecipe> findEffective(@Param("menuItemId") Long menuItemId, @Param("status") RecipeStatus status, @Param("now") LocalDateTime now, Pageable pageable);
}

