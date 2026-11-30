package squid_team.project.lotte_chicken_backend.service.processor.internal;

import java.math.BigDecimal;

import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaIngredient;

public interface IIngredientProcessor {
    JpaIngredient create(String code, String name, Long unitId, BigDecimal minimum);

    JpaIngredient update(Long id, String name, Long unitId, BigDecimal minimum);
}
