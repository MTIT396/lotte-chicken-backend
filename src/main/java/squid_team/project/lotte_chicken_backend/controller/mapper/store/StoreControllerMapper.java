package squid_team.project.lotte_chicken_backend.controller.mapper.store;

import org.mapstruct.Mapper;
import squid_team.project.lotte_chicken_backend.controller.dto.store.CreateStoreRequest;
import squid_team.project.lotte_chicken_backend.controller.dto.store.StoreResponse;
import squid_team.project.lotte_chicken_backend.controller.dto.store.UpdateStoreRequest;
import squid_team.project.lotte_chicken_backend.service.dto.store.StoreDto;

@Mapper(componentModel = "spring")
public interface StoreControllerMapper {

    @org.mapstruct.Mapping(target = "id", ignore = true)
    @org.mapstruct.Mapping(target = "status", ignore = true)
    @org.mapstruct.Mapping(target = "createdAt", ignore = true)
    @org.mapstruct.Mapping(target = "updatedAt", ignore = true)
    StoreDto toDto(CreateStoreRequest request);

    @org.mapstruct.Mapping(target = "id", ignore = true)
    @org.mapstruct.Mapping(target = "status", ignore = true)
    @org.mapstruct.Mapping(target = "createdAt", ignore = true)
    @org.mapstruct.Mapping(target = "updatedAt", ignore = true)
    @org.mapstruct.Mapping(target = "storeCode", ignore = true)
    StoreDto toDto(UpdateStoreRequest request);

    StoreResponse toResponse(StoreDto dto);
}