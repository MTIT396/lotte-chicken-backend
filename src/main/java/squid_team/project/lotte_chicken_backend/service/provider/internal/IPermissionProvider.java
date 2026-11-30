package squid_team.project.lotte_chicken_backend.service.provider.internal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import squid_team.project.lotte_chicken_backend.repository.model.JpaPermission;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

import java.util.List;

public interface IPermissionProvider {
    JpaPermission getById(Long id);

    Page<JpaPermission> search(Pageable pageable, String keyword, GeneralStatus status, String module);

    List<String> getModules();
}

