package squid_team.project.lotte_chicken_backend.controller.dto.menu;

import lombok.*;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

import java.time.LocalDateTime;
import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuCategoryResponse {
    private Long id;
    private String name;
    private String description;
    private GeneralStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

