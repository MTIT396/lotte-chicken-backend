package squid_team.project.lotte_chicken_backend.service.dto.store;

import lombok.*;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoreDto {

    private Long id;
    private String storeCode;
    private String name;
    private String address;
    private String phone;
    private GeneralStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}