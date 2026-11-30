package squid_team.project.lotte_chicken_backend.repository.menu;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaStoreMenuItem;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

import java.util.*;

public interface JpaStoreMenuItemsRepository extends JpaRepository<JpaStoreMenuItem, Long> {
    Optional<JpaStoreMenuItem> findByStoreIdAndMenuItemId(Long storeId, Long menuItemId);

    @Query("""
            select sm from JpaStoreMenuItem sm
            join fetch sm.store s
            join fetch sm.menuItem m
            join fetch m.category c
            where s.id = :storeId
              and (:available is null
                   or (:available = true and sm.isAvailable = true and s.status = :active and m.status = :active and c.status = :active)
                   or (:available = false and (sm.isAvailable = false or s.status <> :active or m.status <> :active or c.status <> :active)))
            order by c.id, m.id
            """)
    List<JpaStoreMenuItem> findMenu(@Param("storeId") Long storeId,
                                    @Param("available") Boolean available, @Param("active") GeneralStatus active);
}

