package squid_team.project.lotte_chicken_backend.service.provider.internal.store;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import squid_team.project.lotte_chicken_backend.common.web.response.PageableObject;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;
import squid_team.project.lotte_chicken_backend.repository.JpaStoresRepository;
import squid_team.project.lotte_chicken_backend.repository.model.JpaStore;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IStoreProvider;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DefaultStoreProvider implements IStoreProvider {

    private final JpaStoresRepository repository;

    @Override
    public PageableObject<List<JpaStore>> getAllStores(Pageable pageable, String keyword, squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus status) {

        var result = repository.search(keyword == null || keyword.isBlank() ? null : keyword.trim(), status, pageable);

        return PageableObject.<List<JpaStore>>builder()
                .content(result.getContent())
                .totalElements(result.getTotalElements())
                .totalPage(result.getTotalPages())
                .currentPage(result.getNumber())
                .build();
    }

    @Override
    public JpaStore getStoreById(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFound("Chi nhánh không tồn tại")
                );
    }
}