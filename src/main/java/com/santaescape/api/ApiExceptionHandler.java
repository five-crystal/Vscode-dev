package com.santaescape.api;

import com.santaescape.exception.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 게임 API의 예외를 JSON으로 바꿔 준다.
 *
 * <p>에러 응답 모양은 국제 표준(RFC 9457, ProblemDetail)을 따른다.</p>
 * <pre>
 * { "type": "about:blank", "title": "Not Found", "status": 404,
 *   "detail": "게임 판을 찾을 수 없습니다: ABCD1234", "instance": "/api/boards/ABCD1234" }
 * </pre>
 */
@RestControllerAdvice(basePackages = "com.santaescape.api")
public class ApiExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail notFound(NotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /** @Valid 검사에 걸린 경우: 어떤 칸이 왜 틀렸는지 모아서 알려 준다 */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail invalid(MethodArgumentNotValidException e) {
        String detail = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
    }
}
