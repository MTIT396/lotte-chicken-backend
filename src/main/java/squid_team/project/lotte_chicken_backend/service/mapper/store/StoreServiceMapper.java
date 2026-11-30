package squid_team.project.lotte_chicken_backend.service.mapper.store;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import squid_team.project.lotte_chicken_backend.repository.model.JpaStore;
import squid_team.project.lotte_chicken_backend.service.dto.store.StoreDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface StoreServiceMapper {

    StoreDto toDto(JpaStore store);

    List<StoreDto> toDto(List<JpaStore> stores);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    JpaStore toJpa(StoreDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "storeCode", ignore = true)
    @Mapping(target = "status", ignore = true)
    @org.mapstruct.BeanMapping(nullValuePropertyMappingStrategy = org.mapstruct.NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void update(
            StoreDto dto,
            @MappingTarget JpaStore store
    );
}