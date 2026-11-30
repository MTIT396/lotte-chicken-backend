package squid_team.project.lotte_chicken_backend.service.dto.store;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateStoreRequestDto {
    private String storeCode;
    private String name;
    private String address;
    private String phone;
}