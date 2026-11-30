package squid_team.project.lotte_chicken_backend.controller.dto.store;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateStoreRequest {

    @NotBlank(message = "Mã chi nhánh không được để trống")
    @Size(max = 30)
    private String storeCode;

    @NotBlank(message = "Tên chi nhánh không được để trống")
    @Size(max = 150)
    private String name;

    @NotBlank(message = "Địa chỉ không được để trống")
    @Size(max = 255)
    private String address;

    @Size(max = 20)
    private String phone;
}