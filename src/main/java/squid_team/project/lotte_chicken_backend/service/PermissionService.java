package squid_team.project.lotte_chicken_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Pageable;
import squid_team.project.lotte_chicken_backend.common.web.response.PageableObject;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.service.dto.permission.PermissionDto;
import squid_team.project.lotte_chicken_backend.service.mapper.permission.PermissionServiceMapper;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IPermissionProvider;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IPermissionProcessor;

import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PermissionService {
    private final IPermissionProvider provider;
    private final IPermissionProcessor processor;
    private final PermissionServiceMapper mapper;

    public PermissionDto getById(Long id) {
        return mapper.toDto(provider.getById(id));
    }

    public PageableObject<List<PermissionDto>> search(Pageable pageable, String keyword, GeneralStatus status, String module) {
        var page = provider.search(pageable, keyword, status, module);
        return PageableObject.<List<PermissionDto>>builder()
                .content(mapper.toDto(page.getContent()))
                .currentPage(page.getNumber())
                .totalPage(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .build();
    }

    @Transactional
    public PermissionDto create(PermissionDto request) {
        return mapper.toDto(processor.create(request));
    }

    @Transactional
    public PermissionDto update(Long id, PermissionDto request) {
        return mapper.toDto(processor.update(id, request));
    }

    @Transactional
    public PermissionDto deactivate(Long id) {
        return mapper.toDto(processor.deactivate(id));
    }

    public List<String> getModules() {
        return provider.getModules();
    }
}

