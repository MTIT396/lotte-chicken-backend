package squid_team.project.lotte_chicken_backend.service;

import squid_team.project.lotte_chicken_backend.repository.model.supplier.JpaSupplier;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.service.provider.internal.ISupplierProvider;
import squid_team.project.lotte_chicken_backend.service.processor.internal.ISupplierProcessor;

import java.math.*;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierService {
    private final ISupplierProvider provider;
    private final ISupplierProcessor processor;

    @Transactional
    public SupplierResponseData create(String code, String name, String contact, String phone, String email, String address) {
        return SupplierResponseData.of(processor.create(code, name, contact, phone, email, address));
    }

    public Page<SupplierResponseData> list(Pageable p, String keyword, GeneralStatus status) {
        return provider.findAll(p, keyword, status).map(SupplierResponseData::of);
    }

    public SupplierResponseData get(Long id) {
        return SupplierResponseData.of(provider.getById(id));
    }

    @Transactional
    public SupplierResponseData update(Long id, String name, String contact, String phone, String email, String address) {
        return SupplierResponseData.of(processor.update(id, name, contact, phone, email, address));
    }

    public record SupplierResponseData(Long id, String supplierCode, String name, String contactPerson, String phone,
                                       String email, String address, GeneralStatus status, LocalDateTime createdAt,
                                       LocalDateTime updatedAt) {
        static SupplierResponseData of(JpaSupplier x) {
            return new SupplierResponseData(x.getId(), x.getSupplierCode(), x.getName(), x.getContactPerson(), x.getPhone(), x.getEmail(), x.getAddress(), x.getStatus(), x.getCreatedAt(), x.getUpdatedAt());
        }
    }
}

