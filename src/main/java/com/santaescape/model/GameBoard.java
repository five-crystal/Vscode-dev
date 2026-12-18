package com.santaescape.model;

import java.time.LocalDateTime;

/**
 * [Model] 게임 판 하나.
 *
 * <p>부모가 "우리 집 크리스마스 게임"처럼 판을 만들어 두면,
 * 아이는 공유 코드(shareCode)가 붙은 링크로 그 판을 플레이한다.
 * 예전 게임에서 브라우저(localStorage)에만 저장하던 설정
 * (공간 3곳, 자물쇠 비밀번호, 진짜 선물 위치)을 이제 DB에 저장한다.</p>
 *
 * <p>공간 3곳의 역할은 게임 규칙상 고정이다.</p>
 * <ol>
 *   <li>공간 1: 과일 카드를 찾아 찍는 곳</li>
 *   <li>공간 2: 재료 카드를 모으고 미로와 퀴즈를 푸는 곳</li>
 *   <li>공간 3: 자물쇠 상자가 있는 곳</li>
 * </ol>
 */
public class GameBoard {

    /** 게임 판 번호 (PK) */
    private Long id;
    /** 이 판을 만든 회원 번호 (FK → member.id) */
    private Long memberId;
    /** 판 이름. 예) 2026 크리스마스 */
    private String title;
    /** 게임 링크에 붙는 공유 코드 (영문+숫자 8자리, 중복 불가) */
    private String shareCode;

    /** 공간 1 이름과 그림 */
    private String room1Name;
    private String room1Icon;
    /** 공간 2 이름과 그림 */
    private String room2Name;
    private String room2Icon;
    /** 공간 3 이름과 그림 */
    private String room3Name;
    private String room3Icon;

    /** 자물쇠 비밀번호 (숫자 3자리) */
    private String lockCode;
    /** 게임이 끝나면 알려 줄 진짜 선물 위치 */
    private String giftPlace;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public GameBoard() {
    }

    /**
     * 이 판이 주어진 회원의 것인지 확인한다.
     * "다른 사람의 판은 보거나 고칠 수 없다"는 업무 규칙을 서비스 계층에서 쓸 때 사용한다.
     */
    public boolean isOwnedBy(Long memberId) {
        return this.memberId != null && this.memberId.equals(memberId);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getShareCode() { return shareCode; }
    public void setShareCode(String shareCode) { this.shareCode = shareCode; }

    public String getRoom1Name() { return room1Name; }
    public void setRoom1Name(String room1Name) { this.room1Name = room1Name; }

    public String getRoom1Icon() { return room1Icon; }
    public void setRoom1Icon(String room1Icon) { this.room1Icon = room1Icon; }

    public String getRoom2Name() { return room2Name; }
    public void setRoom2Name(String room2Name) { this.room2Name = room2Name; }

    public String getRoom2Icon() { return room2Icon; }
    public void setRoom2Icon(String room2Icon) { this.room2Icon = room2Icon; }

    public String getRoom3Name() { return room3Name; }
    public void setRoom3Name(String room3Name) { this.room3Name = room3Name; }

    public String getRoom3Icon() { return room3Icon; }
    public void setRoom3Icon(String room3Icon) { this.room3Icon = room3Icon; }

    public String getLockCode() { return lockCode; }
    public void setLockCode(String lockCode) { this.lockCode = lockCode; }

    public String getGiftPlace() { return giftPlace; }
    public void setGiftPlace(String giftPlace) { this.giftPlace = giftPlace; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
