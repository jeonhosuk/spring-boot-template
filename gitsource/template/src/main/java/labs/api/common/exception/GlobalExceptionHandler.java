package labs.api.common.exception;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import labs.api.common.dto.response.ApiCommonResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.SocketTimeoutException;
import java.sql.SQLException;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Slf4j
@Hidden
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * @Valid 유효성 검사 실패 (@RequestBody)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiCommonResponse<Void>> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException e) {
        String errorMessage = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        return ResponseEntity.badRequest()
                .body(ApiCommonResponse.error(400, errorMessage));
    }

    /**
     * @Validated 유효성 검사 실패 (@RequestParam, @PathVariable)
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiCommonResponse<Void>> handleConstraintViolationException(
            ConstraintViolationException e) {
        String errorMessage = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));

        return ResponseEntity.badRequest()
                .body(ApiCommonResponse.error(400, errorMessage));
    }

    /**
     * JSON 파싱 실패
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiCommonResponse<Void>> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest()
                .body(ApiCommonResponse.error(400, "잘못된 요청 형식입니다."));
    }

    /**
     * 타입 변환 실패
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiCommonResponse<Void>> handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException e) {
        String errorMessage = String.format("'%s' 파라미터의 값이 올바르지 않습니다.", e.getName());
        return ResponseEntity.badRequest()
                .body(ApiCommonResponse.error(400, errorMessage));
    }

    /**
     * 잘못된 요청
     */
    @ExceptionHandler({IllegalArgumentException.class, NoSuchElementException.class})
    public ResponseEntity<ApiCommonResponse<Void>> handleBadRequestException(RuntimeException e) {
        log.warn("잘못된 요청: {}", e.getMessage());
        return ResponseEntity.badRequest()
                .body(ApiCommonResponse.error(400, e.getMessage()));
    }

    /**
     * 타임아웃
     */
    @ExceptionHandler({SocketTimeoutException.class, QueryTimeoutException.class, java.util.concurrent.TimeoutException.class})
    public ResponseEntity<ApiCommonResponse<Void>> handleTimeoutException(HttpServletRequest request, Exception e) {
        log.error("타임아웃: {} {} | {} - {}",
                request.getMethod(), request.getRequestURI(),
                e.getClass().getSimpleName(), e.getMessage());
        return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT)
                .body(ApiCommonResponse.error(504, "요청 시간이 초과되었습니다."));
    }

    /**
     * DB 오류
     */
    @ExceptionHandler(SQLException.class)
    public ResponseEntity<ApiCommonResponse<Void>> handleSQLException(HttpServletRequest request, SQLException e) {
        log.error("DB 에러: {} {} | {} - {}",
                request.getMethod(), request.getRequestURI(),
                e.getClass().getSimpleName(), e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiCommonResponse.error(500, "데이터베이스 오류가 발생했습니다."));
    }

    /**
     * 그 외 모든 예외
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiCommonResponse<Void>> handleException(HttpServletRequest request, Exception e) {
        log.error("에러: {} {} | {} - {}",
                request.getMethod(), request.getRequestURI(),
                e.getClass().getSimpleName(), e.getMessage(), e);
        return ResponseEntity.internalServerError()
                .body(ApiCommonResponse.error(500, "서버 오류가 발생했습니다."));
    }
}
