package squid_team.project.lotte_chicken_backend.controller.dto.supplier;

import lombok.*;
import jakarta.validation.constraints.*;

import java.math.*;
import java.time.*;
import java.util.*;

import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.repository.model.inventory.*;
import squid_team.project.lotte_chicken_backend.repository.model.menu.RecipeStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSupplierRequest {
    @NotBlank
    @Size(max = 30)
    private String supplierCode;
    @NotBlank
    @Size(max = 150)
    private String name;
    @Size(max = 150)
    private String contactPerson;
    @Size(max = 20)
    private String phone;
    @Email
    @Size(max = 255)
    private String email;
    @Size(max = 255)
    private String address;
}

