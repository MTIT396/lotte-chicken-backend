package squid_team.project.lotte_chicken_backend.controller.mapper.auth;

import org.mapstruct.Mapper;
import squid_team.project.lotte_chicken_backend.controller.dto.auth.*;
import squid_team.project.lotte_chicken_backend.service.dto.auth.*;

@Mapper(componentModel = "spring")
public interface AuthControllerMapper {
    SignInRequestDto toDto(SignInRequest request);

    SignInResponse toDomain(SignInResponseDto response);

}
