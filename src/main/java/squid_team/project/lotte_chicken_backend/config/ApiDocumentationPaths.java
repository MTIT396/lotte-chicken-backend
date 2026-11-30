package squid_team.project.lotte_chicken_backend.config;

import java.util.List;

public final class ApiDocumentationPaths {
    public static final String[] MATCHERS = {
            "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**", "/v3/api-docs.yaml"
    };
    private static final List<String> ROOTS = List.of("/swagger-ui", "/v3/api-docs");

    private ApiDocumentationPaths() {
    }

    public static boolean matches(String path) {
        return "/swagger-ui.html".equals(path) || "/v3/api-docs.yaml".equals(path)
                || ROOTS.stream().anyMatch(root -> path.equals(root) || path.startsWith(root + "/"));
    }
}
