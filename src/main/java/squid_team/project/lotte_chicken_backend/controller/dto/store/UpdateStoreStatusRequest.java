package squid_team.project.lotte_chicken_backend.controller.dto.store;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateStoreStatusRequest {
    @NotNull
    private GeneralStatus status;
}
