package squid_team.project.lotte_chicken_backend.controller.dto.store;

import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStoreRequest {

    @jakarta.validation.constraints.Pattern(regexp = ".*\\S.*")
    @Size(max = 150)
    private String name;

    @jakarta.validation.constraints.Pattern(regexp = ".*\\S.*")
    @Size(max = 255)
    private String address;

    @Size(max = 20)
    private String phone;
}