package squid_team.project.lotte_chicken_backend.service;

import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaIngredient;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IIngredientProvider;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IIngredientProcessor;

import java.math.*;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IngredientService {
    private final IIngredientProvider provider;
    private final IIngredientProcessor processor;

    @Transactional
    public IngredientData create(String code, String name, Long unitId, BigDecimal minimum) {
        return IngredientData.of(processor.create(code, name, unitId, minimum));
    }

    public Page<IngredientData> list(Pageable p, String keyword, GeneralStatus status) {
        return provider.findAll(p, keyword, status).map(IngredientData::of);
    }

    @Transactional
    public IngredientData update(Long id, String name, Long unitId, BigDecimal minimum) {
        return IngredientData.of(processor.update(id, name, unitId, minimum));
    }

    public IngredientData get(Long id) {
        return IngredientData.of(provider.getById(id));
    }

    public record IngredientData(Long id, String ingredientCode, String name, Long baseUnitId, String unitCode,
                                 String unitName, String unitType, BigDecimal minimumStock, GeneralStatus status,
                                 LocalDateTime createdAt, LocalDateTime updatedAt) {
        static IngredientData of(JpaIngredient x) {
            var u = x.getBaseUnit();
            return new IngredientData(x.getId(), x.getIngredientCode(), x.getName(), u.getId(), u.getUnitCode(), u.getName(), u.getUnitType(), x.getMinimumStock(), x.getStatus(), x.getCreatedAt(), x.getUpdatedAt());
        }
    }
}

