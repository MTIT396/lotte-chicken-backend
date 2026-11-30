package squid_team.project.lotte_chicken_backend.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import squid_team.project.lotte_chicken_backend.common.web.enumeration.ResponseCode;
import squid_team.project.lotte_chicken_backend.common.web.response.ErrorObject;
import squid_team.project.lotte_chicken_backend.common.web.response.ResponseApi;
import squid_team.project.lotte_chicken_backend.exception.AuthenticationFailedException;
import squid_team.project.lotte_chicken_backend.service.EmployeeService;
import squid_team.project.lotte_chicken_backend.config.ApiDocumentationPaths;
import squid_team.project.lotte_chicken_backend.service.dto.employee.EmployeeDto;
import squid_team.project.lotte_chicken_backend.repository.JpaStoresRepository;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.EmployeeStatus;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.util.JwtUtil;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Slf4j(topic = "FILTER-JWT")
@Component
public class JwtFilter extends OncePerRequestFilter {
    private static final List<String> BYPASS_PATHS = List.of(
            "/api/v1/auth"
//            "/api/docs",
//            "/api/swagger-ui",
//            "/api/api-docs",
//            "/api/actuator"
    );
    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final EmployeeService employeeService;
    private final JpaStoresRepository stores;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return ApiDocumentationPaths.matches(path);
    }

    private String extractToken(String authorizationHeader) {
        log.info("Authorization header: {}", authorizationHeader);
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring("Bearer ".length());
        }
        return null;
    }

    private void validateToken(String token) throws AuthenticationFailedException {
        if (jwtUtil.isTokenExpired(token)) {
            throw new AuthenticationFailedException("Expired JWT token");
        }
        if (!jwtUtil.validateToken(token)) {
            throw new AuthenticationFailedException("Invalid JWT token");
        }
    }

    private Optional<EmployeeDto> extractUserFromToken(String token) {
        String getEmail = jwtUtil.extractEmail(token);
        if (getEmail.isEmpty()) {
            return Optional.empty();
        }
        var data = employeeService.getUserDataByEmail(getEmail);
        return Optional.ofNullable(data);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {
        try {
            //Generate trace id
            String traceId = UUID.randomUUID().toString(); // hoặc lấy từ header nếu có trace-id từ client
            MDC.put("trace.id", traceId);
            String requestUri = request.getRequestURI();
            // Log ra header
            //Bypass OPTIONS
            if (request.getMethod().equals("OPTIONS")) {
                filterChain.doFilter(request, response);
                return;
            }
            // Bypass các path không cần xác thực
            if (BYPASS_PATHS.stream().anyMatch(requestUri::startsWith)) {
                filterChain.doFilter(request, response);
                return;
            }
            // Lấy token từ header Authorization
            String authorizationHeader = request.getHeader("authorization");
            String token = extractToken(authorizationHeader);
            if (token == null) {
                throw new AuthenticationFailedException("Missing Authorization Header");
            }

            validateToken(token);

            // Lấy thông tin user từ token
            Optional<EmployeeDto> userOptional = extractUserFromToken(token);

            if (userOptional.isEmpty()) {
                throw new AuthenticationFailedException("Failed to set user authentication in security context");
            }

            EmployeeDto user = userOptional.get();
            if (user.getStatus() != EmployeeStatus.ACTIVE
                    || stores.findById(user.getStoreId()).filter(s -> s.getStatus() == GeneralStatus.ACTIVE).isEmpty())
                throw new AuthenticationFailedException("Employee or store is not active");

            //            if (requestUri.startsWith("/api/admin") && !Tier.ADMIN.name().equals(user.getTier().name())) {
//                throw new AuthenticationFailedException("You don't have permission to access this endpoint");
//            }

            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(user, null, null);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }

            filterChain.doFilter(request, response);

        } catch (Exception ex) {
            log.error("Authentication error: {}", ex.getMessage());

            String origin = request.getHeader("Origin");
            List<String> allowedOrigins = List.of("http://localhost:5173");

            if (origin != null && allowedOrigins.contains(origin)) {
                response.setHeader("Access-Control-Allow-Origin", origin);
                response.setHeader("Access-Control-Allow-Credentials", "true");
                response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
            }

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            var errorBody = objectMapper.writeValueAsString(
                    ResponseApi.builder()
                            .data(new ErrorObject(ex.getMessage()))
                            .code(ResponseCode.AUTHENTICATION_FAILED.getCode())
                            .message(ResponseCode.AUTHENTICATION_FAILED.getMessage())
                            .status(false)
                            .build()
            );
            response.getWriter().write(errorBody);
        } finally {
            MDC.remove("trace.id");
        }
    }
}
