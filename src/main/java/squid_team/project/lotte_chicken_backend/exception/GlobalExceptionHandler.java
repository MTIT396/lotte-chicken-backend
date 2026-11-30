package squid_team.project.lotte_chicken_backend.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import squid_team.project.lotte_chicken_backend.common.web.enumeration.ResponseCode;
import squid_team.project.lotte_chicken_backend.common.web.response.*;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<ResponseApi<?>> forbidden(org.springframework.security.access.AccessDeniedException exception) {
        return error(HttpStatus.FORBIDDEN, ResponseCode.ERROR, exception.getMessage());
    }

    @ExceptionHandler(OrderConflictException.class)
    public ResponseEntity<ResponseApi<?>> orderConflict(OrderConflictException exception) {
        return error(HttpStatus.CONFLICT, ResponseCode.ERROR, exception.getMessage());
    }

    @ExceptionHandler(org.springframework.dao.PessimisticLockingFailureException.class)
    public ResponseEntity<ResponseApi<?>> concurrentUpdate(org.springframework.dao.PessimisticLockingFailureException exception) {
        return error(HttpStatus.CONFLICT, ResponseCode.ERROR, "Dữ liệu đang được xử lý, vui lòng thử lại");
    }

    @ExceptionHandler(AuthenticationFailedException.class)
    public ResponseEntity<ResponseApi<?>> handlingAuthenticationFailedException(AuthenticationFailedException exception) {
        var response = ResponseApi.<ErrorObject>builder()
                .code(ResponseCode.AUTHENTICATION_FAILED.getCode())
                .message(ResponseCode.AUTHENTICATION_FAILED.getMessage())
                .status(false)
                .data(new ErrorObject(exception.getMessage()))
                .build();
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    @ExceptionHandler(ResourceNotFound.class)
    public ResponseEntity<ResponseApi<?>> notFound(ResourceNotFound exception) {
        return error(HttpStatus.NOT_FOUND, ResponseCode.RESOURCE_NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(DuplicateDataException.class)
    public ResponseEntity<ResponseApi<?>> duplicate(DuplicateDataException exception) {
        return error(HttpStatus.CONFLICT, ResponseCode.DUPLICATE_DATA, exception.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ResponseApi<?>> integrity(DataIntegrityViolationException exception) {
        // Do not expose SQL statements, database structure, or submitted secrets.
        return error(HttpStatus.CONFLICT, ResponseCode.DUPLICATE_DATA, "Dữ liệu bị trùng hoặc vi phạm ràng buộc");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseApi<?>> validation(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(java.util.stream.Collectors.joining("; "));
        return error(HttpStatus.BAD_REQUEST, ResponseCode.VALIDATE_FAILED, message);
    }

    @ExceptionHandler(MissingFieldException.class)
    public ResponseEntity<ResponseApi<?>> handlingMissingFieldException(MissingFieldException exception) {
        var response = ResponseApi.<ErrorObject>builder()
                .code(ResponseCode.MISSING_FIELD.getCode())
                .message(ResponseCode.MISSING_FIELD.getMessage())
                .status(false)
                .data(new ErrorObject(exception.getMessage()))
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(ValidationFailedException.class)
    public ResponseEntity<ResponseApi<?>> handlingValidationFailedException(ValidationFailedException exception) {
        var response = ResponseApi.<ErrorObject>builder()
                .code(ResponseCode.VALIDATE_FAILED.getCode())
                .message(ResponseCode.VALIDATE_FAILED.getMessage())
                .status(false)
                .data(new ErrorObject(exception.getMessage()))
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler({IllegalArgumentException.class, HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class,
            org.springframework.web.bind.MissingRequestHeaderException.class})
    public ResponseEntity<ResponseApi<?>> badRequest(Exception exception) {
        return error(HttpStatus.BAD_REQUEST, ResponseCode.VALIDATE_FAILED,
                exception instanceof IllegalArgumentException && !(exception instanceof MethodArgumentTypeMismatchException)
                        ? exception.getMessage() : "Tham số hoặc nội dung request không hợp lệ");
    }

    private ResponseEntity<ResponseApi<?>> error(HttpStatus status, ResponseCode code, String detail) {
        return ResponseEntity.status(status).body(ResponseApi.<ErrorObject>builder()
                .code(code.getCode()).message(code.getMessage()).status(false)
                .data(new ErrorObject(detail)).build());
    }
}
