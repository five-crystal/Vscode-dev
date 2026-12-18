package com.santaescape.controller;

import com.santaescape.exception.ForbiddenException;
import com.santaescape.exception.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * 화면용 Controller들의 예외를 한 곳에서 처리한다.
 *
 * <p>각 Controller마다 try-catch를 쓰지 않아도, Service가 던진 예외가 여기로 모여
 * 알맞은 에러 화면(JSP)과 상태 코드로 바뀐다.</p>
 *
 * <p>basePackages로 범위를 이 패키지(화면용)로 좁혔다.
 * API 쪽은 JSON으로 답해야 하므로 {@code api.ApiExceptionHandler}가 따로 맡는다.</p>
 */
@ControllerAdvice(basePackages = "com.santaescape.controller")
public class ViewExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound(NotFoundException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "error/404";
    }

    @ExceptionHandler(ForbiddenException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String forbidden(ForbiddenException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "error/403";
    }
}
