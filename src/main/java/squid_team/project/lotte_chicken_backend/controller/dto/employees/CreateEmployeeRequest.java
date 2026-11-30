package squid_team.project.lotte_chicken_backend.controller.dto.employees;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import squid_team.project.lotte_chicken_backend.common.annotation.email.ValidateEmail;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateEmployeeRequest {
    @NotNull(message = "store_id không được để trống")
    private Long storeId;

    @NotBlank(message = "Mã nhân viên không được để trống")
    @Size(max = 30, message = "Mã nhân viên tối đa 30 ký tự")
    private String employeeCode;

    @NotBlank(message = "Tên nhân viên không được để trống")
    @Size(max = 150, message = "Tên nhân viên tối đa 150 ký tự")
    private String fullName;

    @NotBlank(message = "Email không được để trống")
    @ValidateEmail
    @Size(max = 255, message = "Email tối đa 255 ký tự")
    private String email;

    @NotBlank(message = "Mật khẩu không được để trống")
    @Size(min = 8, max = 72, message = "Mật khẩu phải từ 8 đến 72 ký tự")
    private String password;

    @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
    private String phone;
}
