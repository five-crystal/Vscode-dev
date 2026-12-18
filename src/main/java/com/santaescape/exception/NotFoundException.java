package com.santaescape.exception;

/**
 * 찾는 데이터가 없을 때 던지는 예외.
 * 화면 요청이면 404 페이지, API 요청이면 404 JSON으로 바뀐다(예외 처리기 참고).
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
