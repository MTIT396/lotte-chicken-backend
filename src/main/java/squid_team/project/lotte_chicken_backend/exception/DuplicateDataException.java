package squid_team.project.lotte_chicken_backend.exception;

import lombok.Getter;

@Getter
public class DuplicateDataException extends RuntimeException {
    private final String message;

    public DuplicateDataException(String message) {
        super(message);
        this.message = message;
    }
}
