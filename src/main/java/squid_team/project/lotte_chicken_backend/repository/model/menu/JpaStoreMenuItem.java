package squid_team.project.lotte_chicken_backend.repository.model.menu;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

import squid_team.project.lotte_chicken_backend.repository.model.JpaStore;

@Entity
@Table(name = "store_menu_items",
        uniqueConstraints = @UniqueConstraint(name = "uq_store_menu_items", columnNames = {"store_id", "menu_item_id"}))
@Getter
@Setter
public class JpaStoreMenuItem extends MenuAuditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false)
    private JpaStore store;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "menu_item_id", nullable = false)
    private JpaMenuItem menuItem;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal sellingPrice;
    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable;
}

