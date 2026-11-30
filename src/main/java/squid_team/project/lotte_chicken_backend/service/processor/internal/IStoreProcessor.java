package squid_team.project.lotte_chicken_backend.service.processor.internal;

import squid_team.project.lotte_chicken_backend.repository.model.JpaStore;
import squid_team.project.lotte_chicken_backend.service.dto.store.StoreDto;

public interface IStoreProcessor {

    JpaStore createStore(StoreDto request);

    JpaStore updateStore(Long id, StoreDto request);

    JpaStore updateStoreStatus(Long id, boolean active);
}