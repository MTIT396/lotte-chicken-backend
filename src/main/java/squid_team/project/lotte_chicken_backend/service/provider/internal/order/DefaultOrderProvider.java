package squid_team.project.lotte_chicken_backend.service.provider.internal.order;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import squid_team.project.lotte_chicken_backend.exception.AuthenticationFailedException;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;
import squid_team.project.lotte_chicken_backend.repository.JpaEmployeesRepository;
import squid_team.project.lotte_chicken_backend.repository.JpaStoresRepository;
import squid_team.project.lotte_chicken_backend.repository.menu.JpaStoreMenuItemsRepository;
import squid_team.project.lotte_chicken_backend.repository.model.JpaEmployee;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.EmployeeStatus;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaStoreMenuItem;
import squid_team.project.lotte_chicken_backend.repository.model.order.*;
import squid_team.project.lotte_chicken_backend.repository.order.*;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IOrderProvider;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DefaultOrderProvider implements IOrderProvider {
    private final JpaEmployeesRepository employees;
    private final JpaStoresRepository stores;
    private final JpaOrdersRepository orders;
    private final JpaPreparationTasksRepository tasks;
    private final JpaStoreMenuItemsRepository menuItems;

    @Override
    public JpaEmployee actor(Long employeeId, String permission) {
        if (employeeId == null) throw new AuthenticationFailedException("Nhân viên chưa xác thực");
        var employee = employees.findById(employeeId)
                .orElseThrow(() -> new AuthenticationFailedException("Nhân viên không tồn tại"));
        if (employee.getStatus() != EmployeeStatus.ACTIVE || stores.findById(employee.getStoreId())
                .filter(s -> s.getStatus() == GeneralStatus.ACTIVE).isEmpty())
            throw new AuthenticationFailedException("Nhân viên hoặc chi nhánh không hoạt động");
        boolean allowed = employee.getRoles().stream().filter(r -> r.getStatus() == GeneralStatus.ACTIVE)
                .flatMap(r -> r.getPermissions().stream())
                .anyMatch(p -> p.getStatus() == GeneralStatus.ACTIVE && permission.equals(p.getPermissionCode()));
        if (!allowed) throw new AccessDeniedException("Không có quyền " + permission);
        return employee;
    }

    @Override
    public JpaOrder get(Long id, Long storeId) {
        return orders.findByIdAndStoreId(id, storeId)
                .orElseThrow(() -> new ResourceNotFound("Đơn hàng không tồn tại tại chi nhánh"));
    }

    @Override
    public Page<JpaOrder> list(Long storeId, OrderStatus status, String orderCode, Pageable pageable) {
        Specification<JpaOrder> filter = (r, q, cb) -> cb.equal(r.get("store").get("id"), storeId);
        if (status != null) filter = filter.and((r, q, cb) -> cb.equal(r.get("status"), status));
        if (orderCode != null && !orderCode.isBlank())
            filter = filter.and((r, q, cb) -> cb.equal(r.get("orderCode"), orderCode.trim()));
        return orders.findAll(filter, pageable);
    }

    @Override
    public List<JpaStoreMenuItem> menu(Long storeId) {
        return menuItems.findMenu(storeId, true, GeneralStatus.ACTIVE);
    }

    @Override
    public Page<JpaPreparationTask> tasks(Long storeId, PreparationStatus status, Pageable pageable) {
        Specification<JpaPreparationTask> filter = (r, q, cb) -> cb.and(
                cb.equal(r.get("orderItem").get("order").get("store").get("id"), storeId),
                r.get("orderItem").get("order").get("status").in(OrderStatus.PAID, OrderStatus.PREPARING));
        if (status == null)
            filter = filter.and((r, q, cb) -> r.get("status").in(PreparationStatus.QUEUED, PreparationStatus.PREPARING));
        else filter = filter.and((r, q, cb) -> cb.equal(r.get("status"), status));
        // Finished tasks remain queryable after their order is completed.
        if (status == PreparationStatus.COMPLETED || status == PreparationStatus.CANCELLED) {
            filter = (r, q, cb) -> cb.and(cb.equal(r.get("orderItem").get("order").get("store").get("id"), storeId),
                    cb.equal(r.get("status"), status));
        }
        return tasks.findAll(filter, pageable);
    }
}
