package squid_team.project.lotte_chicken_backend.controller.dto.menu;

import lombok.*;
import jakarta.validation.constraints.*;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMenuItemStatusRequest {
    @NotNull
    private GeneralStatus status;
}

