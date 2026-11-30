package squid_team.project.lotte_chicken_backend.controller.dto.menu;

import lombok.*;
import jakarta.validation.constraints.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateMenuItemRequest {
    @NotNull
    @Positive
    private Long categoryId;
    @NotBlank
    @Size(max = 30)
    @Pattern(regexp = "[A-Za-z0-9_-]+")
    private String itemCode;
    @NotBlank
    @Size(max = 150)
    private String name;
    private String description;
    @Size(max = 500)
    private String imageUrl;
}

