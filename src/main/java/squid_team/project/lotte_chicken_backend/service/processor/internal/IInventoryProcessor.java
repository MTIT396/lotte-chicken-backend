package squid_team.project.lotte_chicken_backend.service.processor.internal;

import java.math.BigDecimal;

public interface IInventoryProcessor {
    void adjust(Long storeId, Long ingredientId, BigDecimal quantity, boolean increase, String note, Long employeeId);
}
