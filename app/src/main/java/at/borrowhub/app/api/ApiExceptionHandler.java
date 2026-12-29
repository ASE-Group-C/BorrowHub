package at.borrowhub.app.api;

import at.borrowhub.domain.equipment.EquipmentNotFoundException;
import at.borrowhub.domain.equipment.UnitCodeAlreadyExistsException;
import at.borrowhub.domain.user.InvalidCredentialsException;
import at.borrowhub.domain.user.UserAlreadyExistsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler
    ResponseEntity<ProblemDetail> handleInvalidRequest(final MethodArgumentNotValidException exception) {
        Map<String, String> messagesByField = exception.getFieldErrors().stream()
            .collect(Collectors.toMap(
                FieldError::getField, FieldError::getDefaultMessage, (first, second) -> first));
        return fieldErrors(HttpStatus.BAD_REQUEST, "Invalid request content", messagesByField);
    }

    @ExceptionHandler
    ResponseEntity<ProblemDetail> handleUserAlreadyExists(final UserAlreadyExistsException exception) {
        return fieldErrors(HttpStatus.CONFLICT, exception.getMessage(),
            Map.of(exception.getField(), exception.getMessage()));
    }

    @ExceptionHandler
    ResponseEntity<ProblemDetail> handleInvalidCredentials(final InvalidCredentialsException exception) {
        return ResponseEntity.of(
            ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, exception.getMessage())).build();
    }

    @ExceptionHandler(EquipmentNotFoundException.class)
    ResponseEntity<ProblemDetail> handleEquipmentNotFound() {
        return ResponseEntity.of(
            ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Equipment not found")).build();
    }

    @ExceptionHandler(UnitCodeAlreadyExistsException.class)
    ResponseEntity<ProblemDetail> handleUnitCodeAlreadyExists() {
        return fieldErrors(HttpStatus.CONFLICT, "Unit code already exists",
            Map.of("unitCode", "Unit code already exists"));
    }

    private static ResponseEntity<ProblemDetail> fieldErrors(final HttpStatus status, final String detail,
                                                             final Map<String, String> messagesByField) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setProperty("errors", messagesByField);
        return ResponseEntity.of(problem).build();
    }
}
