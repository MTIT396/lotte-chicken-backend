package squid_team.project.lotte_chicken_backend.common.web;

import org.springframework.data.domain.*;

public final class Pagination {
    private Pagination() {
    }

    public static Pageable of(int page, int size) {
        if (page < 0 || size < 1 || size > 100)
            throw new IllegalArgumentException("page phải >= 0, size phải từ 1 đến 100");
        return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
    }
}

