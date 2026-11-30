package squid_team.project.lotte_chicken_backend.repository.model.inventory;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

import java.math.BigDecimal;
import java.time.LocalDate;

import squid_team.project.lotte_chicken_backend.repository.model.JpaStore;
import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaIngredient;

@Entity
@Table(name = "inventory_batches", uniqueConstraints = @UniqueConstraint(name = "uq_inventory_batch", columnNames = {"store_id", "ingredient_id", "batch_code"}))
@Getter
@Setter
public class JpaInventoryBatch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id")
    private JpaStore store;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ingredient_id")
    private JpaIngredient ingredient;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_item_id")
    private JpaPurchaseOrderItem purchaseOrderItem;
    @Column(name = "batch_code", nullable = false, length = 50)
    private String batchCode;
    @Column(name = "received_quantity", nullable = false, precision = 12, scale = 3)
    private BigDecimal receivedQuantity;
    @Column(name = "remaining_quantity", nullable = false, precision = 12, scale = 3)
    private BigDecimal remainingQuantity;
    @Column(name = "unit_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitCost;
    @Column(name = "received_at", nullable = false)
    private LocalDateTime receivedAt;
    @Column(name = "expiry_date")
    private LocalDate expiryDate;
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

