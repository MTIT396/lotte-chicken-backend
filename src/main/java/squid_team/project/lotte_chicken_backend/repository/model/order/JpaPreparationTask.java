package squid_team.project.lotte_chicken_backend.repository.model.order;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import squid_team.project.lotte_chicken_backend.repository.model.JpaEmployee;
import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaRecipe;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.TreeMap;

@Entity
@Table(name = "preparation_tasks")
@Getter
@Setter
public class JpaPreparationTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_item_id", unique = true)
    private JpaOrderItem orderItem;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipe_id")
    private JpaRecipe recipe;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    private JpaEmployee employee;
    @Column(nullable = false)
    private Integer quantity;
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false, columnDefinition = "preparation_status")
    private PreparationStatus status = PreparationStatus.QUEUED;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    @Column(columnDefinition = "text")
    private String note;
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @ElementCollection
    @CollectionTable(name = "preparation_task_ingredients", joinColumns = @JoinColumn(name = "task_id"))
    @MapKeyColumn(name = "ingredient_id")
    @Column(name = "quantity_required", nullable = false, precision = 12, scale = 3)
    private Map<Long, BigDecimal> ingredients = new TreeMap<>();

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
