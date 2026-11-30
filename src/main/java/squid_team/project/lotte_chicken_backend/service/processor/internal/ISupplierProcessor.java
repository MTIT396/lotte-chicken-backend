package squid_team.project.lotte_chicken_backend.service.processor.internal;

import squid_team.project.lotte_chicken_backend.repository.model.supplier.JpaSupplier;

public interface ISupplierProcessor {
    JpaSupplier create(String code, String name, String contact, String phone, String email, String address);

    JpaSupplier update(Long id, String name, String contact, String phone, String email, String address);
}
