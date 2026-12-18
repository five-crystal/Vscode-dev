-- =====================================================================
-- V1: 처음 테이블 만들기
--
-- Flyway가 서버 시작 때 이 파일을 한 번만 실행하고, 실행한 기록을
-- flyway_schema_history 테이블에 남긴다. 이미 실행한 파일은 고치지 말고,
-- 테이블을 바꿀 때는 V2__설명.sql 처럼 새 파일을 추가한다.
--
-- H2(개발)와 MySQL(배포) 양쪽에서 똑같이 돌아가는 문법만 쓴다.
-- =====================================================================

-- 회원(부모)
CREATE TABLE member (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    login_id    VARCHAR(30)  NOT NULL,
    password    VARCHAR(100) NOT NULL,          -- BCrypt 암호문 (60자)
    nickname    VARCHAR(30)  NOT NULL,
    created_at  TIMESTAMP    NOT NULL,
    CONSTRAINT uk_member_login_id UNIQUE (login_id)
);

-- 게임 판: 예전 게임의 '설정 화면' 값을 저장한다
CREATE TABLE game_board (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    member_id   BIGINT       NOT NULL,
    title       VARCHAR(50)  NOT NULL,
    share_code  VARCHAR(16)  NOT NULL,
    room1_name  VARCHAR(20)  NOT NULL,
    room1_icon  VARCHAR(10)  NOT NULL,
    room2_name  VARCHAR(20)  NOT NULL,
    room2_icon  VARCHAR(10)  NOT NULL,
    room3_name  VARCHAR(20)  NOT NULL,
    room3_icon  VARCHAR(10)  NOT NULL,
    lock_code   CHAR(3)      NOT NULL,
    gift_place  VARCHAR(100) NOT NULL,
    created_at  TIMESTAMP    NOT NULL,
    updated_at  TIMESTAMP    NOT NULL,
    CONSTRAINT uk_game_board_share_code UNIQUE (share_code),
    -- 회원이 탈퇴하면 그 회원의 판도 함께 지운다
    CONSTRAINT fk_game_board_member FOREIGN KEY (member_id) REFERENCES member (id) ON DELETE CASCADE
);

-- 부모가 직접 만든 빈칸 퀴즈
CREATE TABLE question (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    board_id    BIGINT       NOT NULL,
    before_text VARCHAR(100) NOT NULL,
    answer      VARCHAR(20)  NOT NULL,
    after_text  VARCHAR(100) NOT NULL DEFAULT '',
    wrong1      VARCHAR(20)  NOT NULL,
    wrong2      VARCHAR(20)  NOT NULL,
    created_at  TIMESTAMP    NOT NULL,
    CONSTRAINT fk_question_board FOREIGN KEY (board_id) REFERENCES game_board (id) ON DELETE CASCADE
);

-- 플레이 기록: 한 판에 한 줄
CREATE TABLE play_record (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    board_id    BIGINT       NOT NULL,
    mode        VARCHAR(10)  NOT NULL,
    started_at  TIMESTAMP    NOT NULL,
    finished_at TIMESTAMP    NULL,
    wrong_count INT          NOT NULL DEFAULT 0,
    CONSTRAINT fk_play_record_board FOREIGN KEY (board_id) REFERENCES game_board (id) ON DELETE CASCADE
);

-- 단계 통과 기록: 한 판 안에서 단계마다 한 줄
CREATE TABLE stage_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    play_id     BIGINT       NOT NULL,
    stage       VARCHAR(10)  NOT NULL,
    wrong_count INT          NOT NULL DEFAULT 0,
    cleared_at  TIMESTAMP    NOT NULL,
    CONSTRAINT fk_stage_log_play FOREIGN KEY (play_id) REFERENCES play_record (id) ON DELETE CASCADE
);

-- 자주 쓰는 조회 조건에 인덱스
CREATE INDEX idx_game_board_member ON game_board (member_id);
CREATE INDEX idx_question_board ON question (board_id);
CREATE INDEX idx_play_record_board ON play_record (board_id);
CREATE INDEX idx_stage_log_play ON stage_log (play_id);
