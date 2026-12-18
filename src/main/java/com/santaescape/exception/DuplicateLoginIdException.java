package com.santaescape.exception;

/**
 * 회원가입 때 이미 있는 아이디를 고른 경우.
 * Controller가 이 예외를 잡아서 입력 화면에 "이미 쓰는 아이디"라고 보여 준다.
 */
public class DuplicateLoginIdException extends RuntimeException {

    public DuplicateLoginIdException(String loginId) {
        super("이미 사용 중인 아이디입니다: " + loginId);
    }
}
