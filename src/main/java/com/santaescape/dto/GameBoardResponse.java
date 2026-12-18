package com.santaescape.dto;

import com.santaescape.model.GameBoard;
import com.santaescape.model.RoomIcon;
import com.santaescape.support.TimeFormat;

import java.util.List;

/**
 * [DTO] 게임 판 목록과 상세 화면에 보여 줄 값.
 *
 * <p>화면이 필요로 하는 모양(날짜 문자열, 공간 목록, 문제 개수)으로 미리 바꿔서 넘긴다.
 * JSP에서는 계산 없이 ${board.title}, &lt;c:forEach items="${board.rooms}"&gt; 처럼 꺼내 쓰기만 한다.</p>
 */
public record GameBoardResponse(
        Long id,
        String title,
        String shareCode,
        List<Room> rooms,
        String lockCode,
        String giftPlace,
        int questionCount,
        String updatedAt
) {

    /** 공간 3곳의 게임 속 역할 (순서 고정) */
    private static final List<String> ROOM_ROLES = List.of("과일 카드 찾기", "재료 모으기 · 미로 · 퀴즈", "자물쇠 상자");

    /**
     * 공간 하나.
     *
     * @param role  게임에서 이 공간이 하는 역할
     * @param name  공간 이름. 예) 거실
     * @param emoji 공간 그림
     */
    public record Room(String role, String name, String emoji) {
    }

    /** Model → DTO 변환 */
    public static GameBoardResponse of(GameBoard b, int questionCount) {
        List<Room> rooms = List.of(
                room(0, b.getRoom1Name(), b.getRoom1Icon()),
                room(1, b.getRoom2Name(), b.getRoom2Icon()),
                room(2, b.getRoom3Name(), b.getRoom3Icon()));
        return new GameBoardResponse(b.getId(), b.getTitle(), b.getShareCode(), rooms,
                b.getLockCode(), b.getGiftPlace(), questionCount, TimeFormat.dateTime(b.getUpdatedAt()));
    }

    private static Room room(int index, String name, String iconCode) {
        return new Room(ROOM_ROLES.get(index), name, RoomIcon.fromCode(iconCode).getEmoji());
    }
}
