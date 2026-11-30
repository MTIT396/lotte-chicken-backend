package squid_team.project.lotte_chicken_backend.repository.menu;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import squid_team.project.lotte_chicken_backend.repository.model.menu.*;

import java.time.LocalDateTime;
import java.util.List;

public interface JpaRecipesRepository extends JpaRepository<JpaRecipe, Long> {
    @Query("""
            select r from JpaRecipe r
            where r.menuItem.id = :menuItemId and r.status = :status
              and (r.effectiveFrom is null or r.effectiveFrom <= :now)
              and (r.effectiveTo is null or r.effectiveTo > :now)
            order by r.version desc, r.id desc
            """)
    List<JpaRecipe> findEffective(@Param("menuItemId") Long menuItemId,
                                  @Param("status") RecipeStatus status, @Param("now") LocalDateTime now, Pageable pageable);
}

