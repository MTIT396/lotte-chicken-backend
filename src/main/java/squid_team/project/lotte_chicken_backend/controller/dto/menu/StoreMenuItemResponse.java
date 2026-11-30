package squid_team.project.lotte_chicken_backend.controller.dto.menu;

import lombok.*;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

import java.time.LocalDateTime;
import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoreMenuItemResponse {
    private Long id;
    private Long storeId;
    private Long menuItemId;
    private Long categoryId;
    private String categoryName;
    private String itemCode;
    private String name;
    private String description;
    private String imageUrl;
    private BigDecimal sellingPrice;
    private Boolean isAvailable;
    private GeneralStatus status;
    private GeneralStatus categoryStatus;
    private GeneralStatus storeStatus;
    private boolean available;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

