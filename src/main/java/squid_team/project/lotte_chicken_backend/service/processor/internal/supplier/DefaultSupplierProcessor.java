package squid_team.project.lotte_chicken_backend.service.processor.internal.supplier;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import squid_team.project.lotte_chicken_backend.repository.supplier.JpaSuppliersRepository;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.repository.model.supplier.JpaSupplier;
import squid_team.project.lotte_chicken_backend.service.processor.internal.ISupplierProcessor;
import squid_team.project.lotte_chicken_backend.service.provider.internal.ISupplierProvider;
import squid_team.project.lotte_chicken_backend.exception.DuplicateDataException;

import java.util.Locale;

@Component
@RequiredArgsConstructor
public class DefaultSupplierProcessor implements ISupplierProcessor {
    private final JpaSuppliersRepository repository;
    private final ISupplierProvider provider;

    public JpaSupplier create(String c, String n, String cp, String p, String e, String a) {
        c = c.trim().toUpperCase(Locale.ROOT);
        if (repository.existsBySupplierCodeIgnoreCase(c))
            throw new DuplicateDataException("Mã nhà cung cấp đã tồn tại");
        var x = new JpaSupplier();
        x.setSupplierCode(c);
        x.setName(n.trim());
        x.setContactPerson(cp);
        x.setPhone(p);
        x.setEmail(e);
        x.setAddress(a);
        x.setStatus(GeneralStatus.ACTIVE);
        return repository.save(x);
    }

    public JpaSupplier update(Long id, String n, String cp, String p, String e, String a) {
        var x = provider.getById(id);
        if (n == null && cp == null && p == null && e == null && a == null)
            throw new IllegalArgumentException("Vui lòng cung cấp trường cần cập nhật");
        if (n != null) x.setName(n.trim());
        if (cp != null) x.setContactPerson(cp);
        if (p != null) x.setPhone(p);
        if (e != null) x.setEmail(e);
        if (a != null) x.setAddress(a);
        return repository.save(x);
    }
}
