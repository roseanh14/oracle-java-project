
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Jednotny format chybove odpovedi
    private ResponseEntity<Map<String, Object>> error(
            int status, String message, String path) {

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status);
        body.put("error", HttpStatus.valueOf(status).getReasonPhrase());
        body.put("message", message);
        body.put("path", path);

        return ResponseEntity.status(status).body(body);
    }

    // Chyby 400, 404 a dalsi ocekavane HTTP chyby
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleStatus(
            ResponseStatusException e,
            HttpServletRequest request) {

        return error(
                e.getStatusCode().value(),
                e.getReason() == null ? "Request failed" : e.getReason(),
                request.getRequestURI()
        );
    }

    // Chybejici parametr
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> handleMissing(
            MissingServletRequestParameterException e,
            HttpServletRequest request) {

        return error(
                400,
                "Missing parameter: " + e.getParameterName(),
                request.getRequestURI()
        );
    }

    // Spatny datovy typ parametru
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleType(
            MethodArgumentTypeMismatchException e,
            HttpServletRequest request) {

        return error(
                400,
                "Invalid parameter: " + e.getName(),
                request.getRequestURI()
        );
    }
}
