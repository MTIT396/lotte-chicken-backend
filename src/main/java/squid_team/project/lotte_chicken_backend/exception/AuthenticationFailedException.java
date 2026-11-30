package squid_team.project.lotte_chicken_backend.exception;

import lombok.Getter;

@Getter
public class AuthenticationFailedException extends RuntimeException {
    private final String message;

    public AuthenticationFailedException(String message) {
        super(message);
        this.message = message;
    }
}
