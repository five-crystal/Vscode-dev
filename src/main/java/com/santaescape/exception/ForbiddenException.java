package com.santaescape.exception;

/**
 * 로그인은 했지만 남의 데이터에 접근하려 할 때 던지는 예외. (예: 다른 회원의 게임 판 수정)
 * 403 페이지로 바뀐다.
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
