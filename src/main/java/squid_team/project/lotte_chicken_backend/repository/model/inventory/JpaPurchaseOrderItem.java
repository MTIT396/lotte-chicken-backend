package squid_team.project.lotte_chicken_backend.repository.model.inventory;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

import java.math.BigDecimal;

import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaIngredient;

@Entity
@Table(name = "purchase_order_items", uniqueConstraints = @UniqueConstraint(name = "uq_po_item", columnNames = {"purchase_order_id", "ingredient_id"}))
@Getter
@Setter
public class JpaPurchaseOrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "purchase_order_id")
    private JpaPurchaseOrder purchaseOrder;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ingredient_id")
    private JpaIngredient ingredient;
    @Column(name = "ordered_quantity", nullable = false, precision = 12, scale = 3)
    private BigDecimal orderedQuantity;
    @Column(name = "received_quantity", nullable = false, precision = 12, scale = 3)
    private BigDecimal receivedQuantity;
    @Column(name = "unit_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitCost;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;
}

