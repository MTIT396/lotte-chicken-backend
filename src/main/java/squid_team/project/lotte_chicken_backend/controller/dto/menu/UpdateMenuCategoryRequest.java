package squid_team.project.lotte_chicken_backend.controller.dto.menu;

import lombok.*;
import jakarta.validation.constraints.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMenuCategoryRequest {
    @Pattern(regexp = "(?s).*\\S.*")
    @Size(max = 100)
    private String name;
    private String description;
}

