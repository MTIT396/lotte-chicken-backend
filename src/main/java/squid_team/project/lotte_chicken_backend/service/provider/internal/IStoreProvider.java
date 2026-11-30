package squid_team.project.lotte_chicken_backend.service.provider.internal;

import org.springframework.data.domain.Pageable;
import squid_team.project.lotte_chicken_backend.common.web.response.PageableObject;
import squid_team.project.lotte_chicken_backend.repository.model.JpaStore;

import java.util.List;

public interface IStoreProvider {

    PageableObject<List<JpaStore>> getAllStores(Pageable pageable, String keyword, squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus status);

    JpaStore getStoreById(Long id);
}