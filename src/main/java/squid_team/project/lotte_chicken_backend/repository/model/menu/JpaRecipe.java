package squid_team.project.lotte_chicken_backend.repository.model.menu;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "recipes",
        uniqueConstraints = @UniqueConstraint(name = "uq_recipes_item_version", columnNames = {"menu_item_id", "version"}))
@Getter
@Setter
public class JpaRecipe {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "menu_item_id", nullable = false)
    private JpaMenuItem menuItem;
    @Column(nullable = false)
    private Integer version;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RecipeStatus status;
    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}

