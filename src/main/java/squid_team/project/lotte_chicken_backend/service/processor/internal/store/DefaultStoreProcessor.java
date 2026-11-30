package squid_team.project.lotte_chicken_backend.service.processor.internal.store;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import squid_team.project.lotte_chicken_backend.exception.DuplicateDataException;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;
import squid_team.project.lotte_chicken_backend.repository.JpaStoresRepository;
import squid_team.project.lotte_chicken_backend.repository.model.JpaStore;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.service.dto.store.StoreDto;
import squid_team.project.lotte_chicken_backend.service.mapper.store.StoreServiceMapper;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IStoreProcessor;

@Component
@RequiredArgsConstructor
public class DefaultStoreProcessor implements IStoreProcessor {

    private final JpaStoresRepository repository;
    private final StoreServiceMapper mapper;

    @Override
    @Transactional
    public JpaStore createStore(StoreDto request) {

        if (repository.existsByStoreCodeIgnoreCase(request.getStoreCode().trim())) {
            throw new DuplicateDataException(
                    "Mã chi nhánh đã tồn tại"
            );
        }

        request.setStoreCode(request.getStoreCode().trim().toUpperCase(java.util.Locale.ROOT));
        request.setName(request.getName().trim());
        request.setAddress(request.getAddress().trim());
        var store = mapper.toJpa(request);
        store.setStatus(GeneralStatus.ACTIVE);

        return repository.save(store);
    }

    @Override
    @Transactional
    public JpaStore updateStore(Long id, StoreDto request) {

        var store = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFound("Chi nhánh không tồn tại")
                );

        if (request.getName() == null && request.getAddress() == null && request.getPhone() == null) {
            throw new IllegalArgumentException("Vui lòng cung cấp trường cần cập nhật");
        }
        mapper.update(request, store);

        return repository.save(store);
    }

    @Override
    @Transactional
    public JpaStore updateStoreStatus(Long id, boolean active) {

        var store = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFound("Chi nhánh không tồn tại")
                );

        store.setStatus(
                active ? GeneralStatus.ACTIVE : GeneralStatus.INACTIVE
        );

        return repository.save(store);
    }
}