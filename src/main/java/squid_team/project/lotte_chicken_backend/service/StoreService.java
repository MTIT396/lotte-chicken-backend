package squid_team.project.lotte_chicken_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import squid_team.project.lotte_chicken_backend.common.web.response.PageableObject;
import squid_team.project.lotte_chicken_backend.service.dto.store.StoreDto;
import squid_team.project.lotte_chicken_backend.service.mapper.store.StoreServiceMapper;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IStoreProcessor;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IStoreProvider;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StoreService {

    private final StoreServiceMapper mapper;
    private final IStoreProvider provider;
    private final IStoreProcessor processor;

    @Transactional
    public StoreDto createStore(StoreDto request) {
        return mapper.toDto(processor.createStore(request));
    }

    public PageableObject<List<StoreDto>> getAllStores(Pageable pageable, String keyword, squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus status) {

        var data = provider.getAllStores(pageable, keyword, status);

        return PageableObject.<List<StoreDto>>builder()
                .content(mapper.toDto(data.getContent()))
                .currentPage(data.getCurrentPage())
                .totalPage(data.getTotalPage())
                .totalElements(data.getTotalElements())
                .build();
    }

    public StoreDto getStoreById(Long id) {
        return mapper.toDto(provider.getStoreById(id));
    }

    @Transactional
    public StoreDto updateStore(Long id, StoreDto request) {
        return mapper.toDto(processor.updateStore(id, request));
    }

    @Transactional
    public StoreDto updateStoreStatus(Long id, boolean active) {
        return mapper.toDto(processor.updateStoreStatus(id, active));
    }
}