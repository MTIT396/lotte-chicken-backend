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
public class SupplierResponse {
    Long id;
    String supplierCode;
    String name;
    String contactPerson;
    String phone;
    String email;
    String address;
    GeneralStatus status;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}

