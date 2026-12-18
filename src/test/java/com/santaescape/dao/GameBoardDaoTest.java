package com.santaescape.dao;

import com.santaescape.model.GameBoard;
import com.santaescape.model.Member;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * DAO 테스트: MyBatis XML의 SQL이 실제 DB(H2)에서 제대로 도는지 확인한다.
 * {@link Transactional}: 테스트가 끝나면 넣은 데이터를 되돌려서 다른 테스트에 영향을 주지 않는다.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class GameBoardDaoTest {

    @Autowired MemberDao memberDao;
    @Autowired GameBoardDao gameBoardDao;

    @Test
    void 저장하면_번호가_생기고_다시_찾을_수_있다() {
        Long memberId = saveMember("mom");
        GameBoard board = newBoard(memberId, "ABCD2345");

        gameBoardDao.insert(board);

        assertThat(board.getId()).isNotNull(); // useGeneratedKeys 동작 확인
        GameBoard found = gameBoardDao.findByShareCode("ABCD2345").orElseThrow();
        assertThat(found.getTitle()).isEqualTo("크리스마스");
        assertThat(found.getRoom1Name()).isEqualTo("거실");      // room1_name → room1Name 변환 확인
        assertThat(found.isOwnedBy(memberId)).isTrue();
    }

    @Test
    void 내_판만_최근_순으로_나온다() {
        Long me = saveMember("mom");
        Long other = saveMember("dad");
        gameBoardDao.insert(newBoard(me, "AAAA2222"));
        gameBoardDao.insert(newBoard(other, "BBBB3333"));
        gameBoardDao.insert(newBoard(me, "CCCC4444"));

        assertThat(gameBoardDao.findByMemberId(me))
                .extracting(GameBoard::getShareCode)
                .containsExactly("CCCC4444", "AAAA2222");
    }

    @Test
    void 공유_코드_중복을_확인할_수_있다() {
        gameBoardDao.insert(newBoard(saveMember("mom"), "DDDD5555"));

        assertThat(gameBoardDao.existsByShareCode("DDDD5555")).isTrue();
        assertThat(gameBoardDao.existsByShareCode("ZZZZ9999")).isFalse();
    }

    private Long saveMember(String loginId) {
        Member m = new Member(loginId, "{bcrypt}x", loginId, LocalDateTime.now());
        memberDao.insert(m);
        return m.getId();
    }

    private static GameBoard newBoard(Long memberId, String shareCode) {
        GameBoard b = new GameBoard();
        b.setMemberId(memberId);
        b.setTitle("크리스마스");
        b.setShareCode(shareCode);
        b.setRoom1Name("거실"); b.setRoom1Icon("sofa");
        b.setRoom2Name("주방"); b.setRoom2Icon("pot");
        b.setRoom3Name("트리 밑"); b.setRoom3Icon("tree");
        b.setLockCode("123");
        b.setGiftPlace("피아노 의자 밑");
        b.setCreatedAt(LocalDateTime.now());
        b.setUpdatedAt(LocalDateTime.now());
        return b;
    }
}
