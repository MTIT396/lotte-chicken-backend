package squid_team.project.lotte_chicken_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Pageable;
import squid_team.project.lotte_chicken_backend.common.web.response.PageableObject;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.service.dto.role.RoleDto;
import squid_team.project.lotte_chicken_backend.service.mapper.role.RoleServiceMapper;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IRoleProvider;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IRoleProcessor;

import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoleService {
    private final IRoleProvider provider;
    private final IRoleProcessor processor;
    private final RoleServiceMapper mapper;

    public RoleDto getById(Long id) {
        return mapper.toDto(provider.getById(id));
    }

    public PageableObject<List<RoleDto>> search(Pageable pageable, String keyword, GeneralStatus status) {
        var page = provider.search(pageable, keyword, status);
        return PageableObject.<List<RoleDto>>builder().content(mapper.toDto(page.getContent()))
                .currentPage(page.getNumber()).totalPage(page.getTotalPages()).totalElements(page.getTotalElements()).build();
    }

    @Transactional
    public RoleDto create(RoleDto request) {
        return mapper.toDto(processor.create(request));
    }

    @Transactional
    public RoleDto update(Long id, RoleDto request) {
        return mapper.toDto(processor.update(id, request));
    }

    @Transactional
    public RoleDto deactivate(Long id) {
        return mapper.toDto(processor.deactivate(id));
    }

    @Transactional
    public RoleDto replacePermissions(Long id, Set<Long> ids) {
        return mapper.toDto(processor.replacePermissions(id, ids));
    }
}

