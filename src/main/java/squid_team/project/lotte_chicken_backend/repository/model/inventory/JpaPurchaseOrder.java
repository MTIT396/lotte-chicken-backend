package squid_team.project.lotte_chicken_backend.repository.model.inventory;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

import java.math.BigDecimal;
import java.util.*;

import squid_team.project.lotte_chicken_backend.repository.model.JpaStore;
import squid_team.project.lotte_chicken_backend.repository.model.JpaEmployee;
import squid_team.project.lotte_chicken_backend.repository.model.supplier.JpaSupplier;

@Entity
@Table(name = "purchase_orders")
@Getter
@Setter
public class JpaPurchaseOrder extends squid_team.project.lotte_chicken_backend.repository.model.menu.MenuAuditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "purchase_code", nullable = false, unique = true, length = 50)
    private String purchaseCode;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id")
    private JpaStore store;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id")
    private JpaSupplier supplier;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id")
    private JpaEmployee employee;
    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.NAMED_ENUM)
    @Column(nullable = false, columnDefinition = "purchase_order_status")
    private PurchaseOrderStatus status;
    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;
    @Column(columnDefinition = "text")
    private String note;
    @Column(name = "ordered_at")
    private LocalDateTime orderedAt;
    @Column(name = "received_at")
    private LocalDateTime receivedAt;
    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<JpaPurchaseOrderItem> items = new ArrayList<>();
}

