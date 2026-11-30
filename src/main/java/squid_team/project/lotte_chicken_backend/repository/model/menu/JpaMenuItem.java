package squid_team.project.lotte_chicken_backend.repository.model.menu;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "menu_items")
@Getter
@Setter
public class JpaMenuItem extends MenuAuditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private JpaMenuCategory category;
    @Column(nullable = false, unique = true, length = 30)
    private String itemCode;
    @Column(nullable = false, length = 150)
    private String name;
    @Column(columnDefinition = "text")
    private String description;
    @Column(length = 500)
    private String imageUrl;
    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.NAMED_ENUM)
    @Column(nullable = false, columnDefinition = "general_status")
    private squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus status;
}

