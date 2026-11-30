package squid_team.project.lotte_chicken_backend.controller.process.menu;

import org.springframework.data.domain.Page;
import squid_team.project.lotte_chicken_backend.common.web.enumeration.ResponseCode;
import squid_team.project.lotte_chicken_backend.common.web.response.*;

import java.util.List;

final class MenuResponses {
    private MenuResponses() {
    }

    static <T> ResponseApi<T> success(T data) {
        return ResponseApi.<T>builder().code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage()).status(true).data(data).build();
    }

    static <T> PageableObject<List<T>> page(Page<T> data) {
        return PageableObject.<List<T>>builder()
                .content(data.getContent())
                .currentPage(data.getNumber())
                .totalPage(data.getTotalPages())
                .totalElements(data.getTotalElements()).build();
    }
}

