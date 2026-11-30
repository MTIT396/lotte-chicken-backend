package squid_team.project.lotte_chicken_backend.service.processor.internal.ingredient;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import squid_team.project.lotte_chicken_backend.repository.inventory.JpaIngredientsRepository;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaIngredient;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IIngredientProvider;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IIngredientProcessor;
import squid_team.project.lotte_chicken_backend.exception.DuplicateDataException;

import java.math.BigDecimal;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class DefaultIngredientProcessor implements IIngredientProcessor {
    private final JpaIngredientsRepository repository;
    private final IIngredientProvider provider;

    public JpaIngredient create(String c, String n, Long u, BigDecimal m) {
        c = c.trim().toUpperCase(Locale.ROOT);
        if (repository.existsByIngredientCodeIgnoreCase(c))
            throw new DuplicateDataException("Mã nguyên liệu đã tồn tại");
        var x = new JpaIngredient();
        x.setIngredientCode(c);
        x.setName(n.trim());
        x.setBaseUnit(provider.getUnit(u));
        x.setMinimumStock(m);
        x.setStatus(GeneralStatus.ACTIVE);
        return repository.save(x);
    }

    public JpaIngredient update(Long id, String n, Long u, BigDecimal m) {
        var x = provider.getById(id);
        if (n == null && u == null && m == null)
            throw new IllegalArgumentException("Vui lòng cung cấp trường cần cập nhật");
        if (n != null) x.setName(n.trim());
        if (u != null) x.setBaseUnit(provider.getUnit(u));
        if (m != null) x.setMinimumStock(m);
        return repository.save(x);
    }
}
