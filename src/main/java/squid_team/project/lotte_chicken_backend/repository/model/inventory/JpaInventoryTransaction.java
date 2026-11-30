package squid_team.project.lotte_chicken_backend.repository.model.inventory;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

import java.util.*;

import squid_team.project.lotte_chicken_backend.repository.model.JpaStore;
import squid_team.project.lotte_chicken_backend.repository.model.JpaEmployee;
import squid_team.project.lotte_chicken_backend.repository.model.inventory.*;

@Entity
@Table(name = "inventory_transactions")
@Getter
@Setter
public class JpaInventoryTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id")
    private JpaStore store;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id")
    private JpaEmployee employee;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id")
    private JpaPurchaseOrder purchaseOrder;
    @Column(name = "transaction_code", nullable = false, unique = true, length = 50)
    private String transactionCode;
    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.NAMED_ENUM)
    @Column(name = "transaction_type", nullable = false, columnDefinition = "inventory_transaction_type")
    private InventoryTransactionType transactionType;
    @Column(name = "reference_code", length = 50)
    private String referenceCode;
    @Column(columnDefinition = "text")
    private String note;
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @OneToMany(mappedBy = "transaction", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<JpaInventoryTransactionItem> items = new ArrayList<>();
}

