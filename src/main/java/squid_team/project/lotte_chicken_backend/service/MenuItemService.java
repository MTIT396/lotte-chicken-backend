package squid_team.project.lotte_chicken_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.service.dto.menu.*;
import squid_team.project.lotte_chicken_backend.service.mapper.menu.MenuServiceMapper;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IMenuItemProcessor;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IMenuItemProvider;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IMenuRecipeProvider;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MenuItemService {
    private final IMenuItemProvider provider;
    private final IMenuItemProcessor processor;
    private final IMenuRecipeProvider recipeProvider;
    private final MenuServiceMapper mapper;

    @Transactional
    public MenuItemDto create(MenuItemDto request) {
        return mapper.toDto(processor.create(request));
    }

    public Page<MenuItemDto> findAll(Pageable pageable, String keyword, GeneralStatus status, Long categoryId) {
        return provider.findAll(pageable, keyword, status, categoryId).map(mapper::toDto);
    }

    public MenuItemDto getById(Long id) {
        return mapper.toDto(provider.getById(id));
    }

    @Transactional
    public MenuItemDto update(Long id, MenuItemDto request) {
        return mapper.toDto(processor.update(id, request));
    }

    @Transactional
    public MenuItemDto updateStatus(Long id, GeneralStatus status) {
        return mapper.toDto(processor.updateStatus(id, status));
    }

    public MenuItemRecipeDto getRecipe(Long id) {
        return recipeProvider.getRecipe(id);
    }
}

