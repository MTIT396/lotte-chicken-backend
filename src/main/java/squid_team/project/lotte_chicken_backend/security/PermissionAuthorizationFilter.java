package squid_team.project.lotte_chicken_backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import squid_team.project.lotte_chicken_backend.common.web.enumeration.ResponseCode;
import squid_team.project.lotte_chicken_backend.common.web.response.ErrorObject;
import squid_team.project.lotte_chicken_backend.common.web.response.ResponseApi;
import squid_team.project.lotte_chicken_backend.repository.JpaEmployeesRepository;
import squid_team.project.lotte_chicken_backend.repository.model.JpaEmployee;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.EmployeeStatus;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.service.dto.employee.EmployeeDto;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.*;

@Component
@RequiredArgsConstructor
public class PermissionAuthorizationFilter extends OncePerRequestFilter {
    private final JpaEmployeesRepository employees;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        var principal = SecurityContextHolder.getContext().getAuthentication() == null
                ? null : SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof EmployeeDto employee)) {
            chain.doFilter(request, response);
            return;
        }
        var permission = permission(request.getMethod(), request.getRequestURI());
        if (permission == null) {
            chain.doFilter(request, response);
            return;
        }
        var entity = employees.findById(employee.getId()).orElseThrow(() -> new AccessDeniedException("Nhân viên không tồn tại"));
        boolean allowed = employees.hasActivePermission(entity.getId(), EmployeeStatus.ACTIVE, GeneralStatus.ACTIVE, permission);
        if (!allowed) {
            write(response, HttpServletResponse.SC_FORBIDDEN, "Không có quyền " + permission);
            return;
        }
        if (requiresStoreScope(request.getRequestURI())) {
            var requestedStore = requestedStore(request);
            if (requestedStore != null && !requestedStore.equals(entity.getStoreId())) {
                write(response, HttpServletResponse.SC_FORBIDDEN, "Không được truy cập chi nhánh khác");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private static String permission(String method, String uri) {
        if (uri.startsWith("/api/v1/auth/") || uri.startsWith("/api/v1/health")) return null;
        if (uri.startsWith("/api/v1/payment-methods"))
            return method.equals("GET") ? "PAYMENT_METHOD_VIEW" : "PAYMENT_METHOD_MANAGE";
        if (uri.startsWith("/api/v1/payments"))
            return method.equals("GET") ? "PAYMENT_VIEW" : method.equals("POST") ? "PAYMENT_CREATE" : "PAYMENT_PROCESS";
        if (uri.startsWith("/api/v1/refunds"))
            return method.equals("GET") ? "REFUND_VIEW" : method.equals("POST") ? "REFUND_CREATE" : "REFUND_PROCESS";
        if (uri.startsWith("/api/v1/pos")) return "POS_MENU_VIEW";
        if (uri.startsWith("/api/v1/orders")) return switch (method) {
            case "GET" -> "ORDER_VIEW";
            case "POST" ->
                    uri.endsWith("/cancel") ? "ORDER_CANCEL" : uri.endsWith("/pay") ? "ORDER_PAY" : uri.endsWith("/confirm") ? "ORDER_UPDATE" : uri.matches(".*/items") ? "ORDER_UPDATE" : "ORDER_CREATE";
            case "PUT", "DELETE" -> "ORDER_UPDATE";
            default -> "ORDER_VIEW";
        };
        if (uri.startsWith("/api/v1/kitchen")) return method.equals("GET") ? "KITCHEN_VIEW" : "KITCHEN_UPDATE";
        if (uri.startsWith("/api/v1/employees/"))
            return uri.endsWith("/roles") ? (method.equals("GET") ? "EMPLOYEE_ROLE_VIEW" : "EMPLOYEE_ROLE_UPDATE") : switch (method) {
                case "GET" -> "EMPLOYEE_VIEW";
                case "DELETE" -> "EMPLOYEE_DELETE";
                default -> "EMPLOYEE_UPDATE";
            };
        if (uri.equals("/api/v1/employees")) return method.equals("GET") ? "EMPLOYEE_VIEW" : "EMPLOYEE_CREATE";
        if (uri.startsWith("/api/v1/stores/"))
            return uri.contains("/menu") ? (method.equals("GET") ? "MENU_VIEW" : "MENU_UPDATE") : "STORE_UPDATE";
        if (uri.equals("/api/v1/stores")) return method.equals("GET") ? "STORE_VIEW" : "STORE_CREATE";
        if (uri.startsWith("/api/v1/roles/"))
            return uri.endsWith("/permissions") ? "ROLE_PERMISSION_UPDATE" : switch (method) {
                case "GET" -> "ROLE_VIEW";
                case "DELETE" -> "ROLE_DELETE";
                default -> "ROLE_UPDATE";
            };
        if (uri.equals("/api/v1/roles")) return method.equals("GET") ? "ROLE_VIEW" : "ROLE_CREATE";
        if (uri.startsWith("/api/v1/permissions/"))
            return uri.endsWith("/modules") ? "PERMISSION_VIEW" : switch (method) {
                case "GET" -> "PERMISSION_VIEW";
                case "DELETE" -> "PERMISSION_DELETE";
                default -> "PERMISSION_UPDATE";
            };
        if (uri.equals("/api/v1/permissions")) return method.equals("GET") ? "PERMISSION_VIEW" : "PERMISSION_CREATE";
        if (uri.startsWith("/api/v1/menu-categories"))
            return method.equals("GET") ? "MENU_VIEW" : method.equals("POST") ? "MENU_CREATE" : "MENU_UPDATE";
        if (uri.startsWith("/api/v1/menu-items") || uri.startsWith("/api/v1/menu/items"))
            return method.equals("GET") ? "MENU_VIEW" : method.equals("POST") ? "MENU_CREATE" : "MENU_UPDATE";
        if (uri.startsWith("/api/v1/ingredients"))
            return method.equals("GET") ? "INGREDIENT_VIEW" : "INGREDIENT_MANAGE";
        if (uri.startsWith("/api/v1/recipes")) return method.equals("GET") ? "RECIPE_VIEW" : "RECIPE_MANAGE";
        if (uri.startsWith("/api/v1/suppliers")) return method.equals("GET") ? "SUPPLIER_VIEW" : "SUPPLIER_MANAGE";
        if (uri.startsWith("/api/v1/purchase-orders"))
            return method.equals("GET") ? "PURCHASE_VIEW" : uri.endsWith("/receive") ? "PURCHASE_RECEIVE" : "PURCHASE_CREATE";
        if (uri.startsWith("/api/v1/inventory"))
            return uri.endsWith("/adjustments") ? "INVENTORY_ADJUST" : "INVENTORY_VIEW";
        return null;
    }

    private static boolean requiresStoreScope(String uri) {
        return uri.startsWith("/api/v1/inventory") || uri.startsWith("/api/v1/stores/");
    }

    private static Long requestedStore(HttpServletRequest request) {
        var value = request.getParameter("storeId");
        if (value != null) try {
            return Long.valueOf(value);
        } catch (NumberFormatException ignored) {
            return null;
        }
        var parts = request.getRequestURI().split("/");
        for (int i = 0; i < parts.length - 1; i++)
            if ("stores".equals(parts[i]) && i + 1 < parts.length) try {
                return Long.valueOf(parts[i + 1]);
            } catch (NumberFormatException ignored) {
                return null;
            }
        return null;
    }

    private void write(HttpServletResponse response, int status, String detail) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write(objectMapper.writeValueAsString(ResponseApi.builder().code(ResponseCode.ERROR.getCode()).message(ResponseCode.ERROR.getMessage()).status(false).data(new ErrorObject(detail)).build()));
    }
}
