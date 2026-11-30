package squid_team.project.lotte_chicken_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.service.dto.menu.*;
import squid_team.project.lotte_chicken_backend.service.mapper.menu.MenuServiceMapper;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IMenuCategoryProcessor;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IMenuCategoryProvider;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MenuCategoryService {
    private final IMenuCategoryProvider provider;
    private final IMenuCategoryProcessor processor;
    private final MenuServiceMapper mapper;

    @Transactional
    public MenuCategoryDto create(MenuCategoryDto request) {
        return mapper.toDto(processor.create(request));
    }

    public Page<MenuCategoryDto> findAll(Pageable pageable, String keyword, GeneralStatus status) {
        return provider.findAll(pageable, keyword, status).map(mapper::toDto);
    }

    public MenuCategoryDto getById(Long id) {
        return mapper.toDto(provider.getById(id));
    }

    @Transactional
    public MenuCategoryDto update(Long id, MenuCategoryDto request) {
        return mapper.toDto(processor.update(id, request));
    }

    @Transactional
    public MenuCategoryDto deactivate(Long id) {
        return mapper.toDto(processor.deactivate(id));
    }
}

