package com.santaescape.service;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/**
 * 게임 링크에 붙일 공유 코드를 만든다. 예) K7M2QX9P
 *
 * <p>헷갈리는 글자(0과 O, 1과 I, L)는 뺐다. 부모가 링크를 손으로 옮겨 적어도 틀리지 않게.
 * 8자리 × 31글자 = 약 8,500억 가지라서 남이 코드를 짐작해 들어오기 어렵다.</p>
 */
@Component
public class ShareCodeGenerator {

    private static final String ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final int LENGTH = 8;

    /** 예측하기 어려운 난수 생성기 (보안용) */
    private final SecureRandom random = new SecureRandom();

    public String generate() {
        StringBuilder sb = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }
}
