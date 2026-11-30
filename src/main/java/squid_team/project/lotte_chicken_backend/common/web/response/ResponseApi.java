package squid_team.project.lotte_chicken_backend.common.web.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResponseApi<T> {
    private String message;
    private String code;
    private boolean status;
    private T data;
    @JsonProperty("stack_trace")
    private StackTraceElement[] stackTrace;
}
