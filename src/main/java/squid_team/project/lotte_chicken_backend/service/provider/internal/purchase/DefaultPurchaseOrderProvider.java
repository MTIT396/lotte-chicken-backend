package squid_team.project.lotte_chicken_backend.service.provider.internal.purchase;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.exception.*;
import squid_team.project.lotte_chicken_backend.repository.*;
import squid_team.project.lotte_chicken_backend.repository.inventory.*;
import squid_team.project.lotte_chicken_backend.repository.supplier.*;
import squid_team.project.lotte_chicken_backend.repository.recipe.*;
import squid_team.project.lotte_chicken_backend.repository.menu.*;
import squid_team.project.lotte_chicken_backend.repository.model.*;
import squid_team.project.lotte_chicken_backend.repository.model.menu.*;
import squid_team.project.lotte_chicken_backend.repository.model.inventory.*;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.*;

import java.util.*;

import squid_team.project.lotte_chicken_backend.service.provider.internal.IPurchaseOrderProvider;

@Component
@RequiredArgsConstructor
public class DefaultPurchaseOrderProvider implements IPurchaseOrderProvider {
    private final JpaPurchaseOrdersRepository orders;

    public Page<JpaPurchaseOrder> findAll(Pageable pageable) {
        return orders.findAll(pageable);
    }

    public JpaPurchaseOrder getById(Long id) {
        return orders.findById(id).orElseThrow(() -> new ResourceNotFound("Phiếu nhập không tồn tại"));
    }
}
