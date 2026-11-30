package squid_team.project.lotte_chicken_backend.service.dto.menu;

import lombok.*;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

import java.time.LocalDateTime;
import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuCategoryDto {
    private Long id;
    private String name;
    private String description;
    private GeneralStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

