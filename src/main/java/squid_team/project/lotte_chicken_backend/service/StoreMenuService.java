package squid_team.project.lotte_chicken_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import squid_team.project.lotte_chicken_backend.service.dto.menu.*;
import squid_team.project.lotte_chicken_backend.service.mapper.menu.MenuServiceMapper;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IStoreMenuProcessor;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IStoreMenuProvider;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StoreMenuService {
    private final IStoreMenuProvider provider;
    private final IStoreMenuProcessor processor;
    private final MenuServiceMapper mapper;

    public List<StoreMenuItemDto> getMenu(Long storeId, Boolean available) {
        return provider.getMenu(storeId, available).stream().map(mapper::toDto).toList();
    }

    @Transactional
    public StoreMenuItemDto upsert(Long storeId, Long menuItemId, StoreMenuItemDto request) {
        return mapper.toDto(processor.upsert(storeId, menuItemId, request));
    }
}

