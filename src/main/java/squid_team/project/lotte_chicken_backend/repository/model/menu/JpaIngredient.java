package squid_team.project.lotte_chicken_backend.repository.model.menu;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

@Entity
@Table(name = "ingredients")
@Getter
@Setter
public class JpaIngredient extends MenuAuditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 30)
    private String ingredientCode;
    @Column(nullable = false, length = 150)
    private String name;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "base_unit_id", nullable = false)
    private JpaUnit baseUnit;
    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal minimumStock;
    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.NAMED_ENUM)
    @Column(nullable = false, columnDefinition = "general_status")
    private GeneralStatus status;
}

