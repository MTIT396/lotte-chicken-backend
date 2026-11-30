package squid_team.project.lotte_chicken_backend.repository.model.supplier;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

@Entity
@Table(name = "suppliers")
@Getter
@Setter
public class JpaSupplier extends squid_team.project.lotte_chicken_backend.repository.model.menu.MenuAuditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "supplier_code", nullable = false, unique = true, length = 30)
    private String supplierCode;
    @Column(nullable = false, length = 150)
    private String name;
    @Column(name = "contact_person", length = 150)
    private String contactPerson;
    @Column(length = 20)
    private String phone;
    @Column(length = 255)
    private String email;
    @Column(length = 255)
    private String address;
    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.NAMED_ENUM)
    @Column(nullable = false, columnDefinition = "general_status")
    private GeneralStatus status;
}

