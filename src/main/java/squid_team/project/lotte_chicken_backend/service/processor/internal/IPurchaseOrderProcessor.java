package squid_team.project.lotte_chicken_backend.service.processor.internal;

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

public interface IPurchaseOrderProcessor {
    JpaPurchaseOrder create(Long storeId, Long supplierId, Long employeeId, String note, List<squid_team.project.lotte_chicken_backend.service.PurchaseOrderService.ItemIn> input);

    JpaPurchaseOrder receive(Long id);
}
