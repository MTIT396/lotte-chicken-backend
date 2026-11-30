package squid_team.project.lotte_chicken_backend.controller.mapper.employee;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import squid_team.project.lotte_chicken_backend.common.web.response.PageableObject;
import squid_team.project.lotte_chicken_backend.controller.dto.employees.CreateEmployeeRequest;
import squid_team.project.lotte_chicken_backend.controller.dto.employees.EmployeeResponse;
import squid_team.project.lotte_chicken_backend.controller.dto.employees.UpdateEmployeeRequest;
import squid_team.project.lotte_chicken_backend.service.dto.employee.CreateEmployeeRequestDto;
import squid_team.project.lotte_chicken_backend.service.dto.employee.EmployeeDto;

import java.util.List;


@Mapper(componentModel = "spring")
public interface EmployeeControllerMapper {
    CreateEmployeeRequestDto toDto(CreateEmployeeRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "storeId", ignore = true)
    @Mapping(target = "employeeCode", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    EmployeeDto toDto(UpdateEmployeeRequest request);

    EmployeeResponse toDomain(EmployeeDto employee);

    List<EmployeeResponse> toDomain(List<EmployeeDto> employees);

    default PageableObject<List<EmployeeResponse>> toDomain(
            PageableObject<List<EmployeeDto>> pageableObject) {
        if (pageableObject == null) {
            return null;
        }
        return PageableObject.<List<EmployeeResponse>>builder()
                .content(toDomain(pageableObject.getContent())).
                totalElements(pageableObject.getTotalElements()).
                totalPage(pageableObject.getTotalPage()).
                currentPage(pageableObject.getCurrentPage())
                .build();
    }
}
