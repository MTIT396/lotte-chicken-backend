package squid_team.project.lotte_chicken_backend.repository;

import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;

import java.util.*;

/**
 * Adds predicates only for supplied filters, avoiding untyped nullable SQL parameters.
 */
public final class SearchSpecifications {
    private SearchSpecifications() {
    }

    public static <T> Specification<T> filters(String keyword, Object status, Map<String, Object> exact, String... fields) {
        return (root, query, cb) -> {
            var predicates = new ArrayList<Predicate>();
            if (status != null) predicates.add(cb.equal(root.get("status"), status));
            exact.forEach((field, value) -> {
                if (value != null) predicates.add(cb.equal(root.get(field), value));
            });
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT).replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
                predicates.add(cb.or(Arrays.stream(fields).map(field -> cb.like(cb.lower(root.<String>get(field)), pattern, '!')).toArray(Predicate[]::new)));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
