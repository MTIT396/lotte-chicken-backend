package squid_team.project.lotte_chicken_backend.repository.model.inventory;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

import java.math.BigDecimal;

import squid_team.project.lotte_chicken_backend.repository.model.inventory.*;

@Entity
@Table(name = "inventory_transaction_items")
@Getter
@Setter
public class JpaInventoryTransactionItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_id")
    private JpaInventoryTransaction transaction;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batch_id")
    private JpaInventoryBatch batch;
    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantity;
    @Column(name = "unit_cost", precision = 12, scale = 2)
    private BigDecimal unitCost;
    @Column(length = 255)
    private String note;
}

