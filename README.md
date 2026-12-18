# 🎁 산타의 선물 찾기: 관리 사이트 + 게임 API 서버

아이용 QR 방탈출 웹게임 [산타의 선물 찾기](https://github.com/five-crystal/QRgame)에 붙이는 백엔드입니다.
원래 게임은 서버 없이 브라우저(localStorage)에만 설정을 저장했습니다. 이 프로젝트는 그 부분을 서버와 DB로 옮기고,
부모가 게임 판을 만들고, 퀴즈를 직접 내고, 아이의 플레이 기록을 볼 수 있는 관리 사이트를 더합니다.

| 화면 | 하는 일 |
|---|---|
| 회원가입 / 로그인 | 부모 계정. 비밀번호는 BCrypt로 암호화해서 저장 |
| 게임 판 관리 | 공간 3곳 이름과 그림, 자물쇠 비밀번호, 진짜 선물 위치. 판마다 공유 코드가 붙은 게임 링크 생성 |
| 빈칸 퀴즈 관리 | 게임의 퀴즈 단계에 나올 문제를 직접 등록, 수정, 삭제 |
| 플레이 기록 | 판별 기록과 통계(최고 기록, 평균 틀린 횟수), 단계별로 걸린 시간 |
| 게임 API | 게임(JS)이 판 설정을 받아 가고, 시작, 단계 통과, 끝을 알림 |

## 기술 스택

| 구분 | 기술 |
|---|---|
| 언어 / 프레임워크 | Java 21, Spring Boot 4.2 (Spring MVC) |
| View | JSP + JSTL (스크립틀릿 없이 태그와 EL만 사용), 공통 태그 파일 |
| DB 접근 | MyBatis (DAO 인터페이스 + XML 매퍼) |
| DB | 개발: H2 (설치 불필요, MySQL 호환 모드) / 배포: MySQL 8 |
| DB 버전 관리 | Flyway |
| 보안 | Spring Security (폼 로그인, BCrypt, CSRF, 소유자 확인) |
| 검증 / 에러 | Bean Validation, `@ControllerAdvice`, ProblemDetail(RFC 9457) |
| API 문서 | springdoc-openapi (Swagger UI) |
| 테스트 | JUnit 5, MockMvc, AssertJ, 시각 고정용 테스트 Clock |
| 배포 | Docker (멀티 스테이지), Docker Compose, GitHub Actions CI |

## 구조: MVC와 계층 분리

```
브라우저 ─┬─ 부모 (JSP 화면) ──→ controller/*Controller   (@Controller, 뷰 이름을 돌려줌)
          └─ 아이 (게임 JS) ───→ api/GameApiController     (@RestController, JSON을 돌려줌)
                                         │  DTO (입력 Form / 응답 Response)
                                         ▼
                                  service/*Service          업무 규칙, 트랜잭션, 소유자 확인
                                         │  Model (도메인 객체)
                                         ▼
                                  dao/*Dao  +  resources/mapper/*.xml   (MyBatis, SQL만 담당)
                                         │
                                         ▼
                                   H2 (개발) / MySQL (배포)
```

| 계층 | 위치 | 역할 | 예 |
|---|---|---|---|
| **Model** | `model/` | DB 한 줄에 대응하는 도메인 객체와 enum. 스스로 계산할 수 있는 규칙을 가짐 | `GameBoard.isOwnedBy()`, `PlayRecord.elapsed()` |
| **DTO** | `dto/`, `dto/api/` | 계층과 화면 사이에서 옮기는 데이터. Java `record`로 작성 | `GameBoardForm`(입력 + 검증), `PlayRecordSummary`(화면용) |
| **DAO** | `dao/`, `resources/mapper/` | SQL 실행만 담당. 인터페이스와 XML이 이름으로 연결됨 | `PlayRecordDao.finish()` |
| **Service** | `service/` | 업무 규칙: "내 판만 수정", 걸린 시간과 통계 계산, 공유 코드 생성 | `PlayRecordService.stats()` |
| **Controller** | `controller/`, `api/` | 요청을 받고, 검증 결과를 보고, 화면이나 JSON을 고름 | `GameBoardController.create()` |
| **View** | `webapp/WEB-INF/views/` | JSP. 계산 없이 Model에 담긴 DTO를 보여 주기만 함 | `board/detail.jsp` |

```
src/main/java/com/santaescape
├── SantaEscapeApplication.java
├── model/        Member, GameBoard, Question, PlayRecord, StageLog, GameMode, Stage, RoomIcon
├── dto/          MemberJoinForm, GameBoardForm, QuestionForm, *Response, PlayRecordSummary, RecordStats
│   └── api/      GameSettingsResponse, PlayStartRequest/Response, StageClearRequest
├── dao/          MemberDao, GameBoardDao, QuestionDao, PlayRecordDao, StageLogDao
├── service/      MemberService, GameBoardService, QuestionService, PlayRecordService, ShareCodeGenerator
├── controller/   Home, Auth, GameBoard, Question, PlayRecord, ViewExceptionHandler
├── api/          GameApiController, ApiExceptionHandler
├── security/     LoginMember, LoginMemberService
├── config/       SecurityConfig, ClockConfig
├── exception/    NotFoundException, ForbiddenException, DuplicateLoginIdException
└── support/      TimeFormat
src/main/resources
├── application.yml           공통 설정 + dev / prod 프로필
├── db/migration/V1__*.sql    테이블 생성 (Flyway)
└── mapper/*.xml              MyBatis SQL
src/main/webapp/WEB-INF
├── views/                    JSP 화면 (common/header.jspf, footer.jspf 공통 레이아웃)
└── tags/                     csrf.tag, fieldError.tag, globalError.tag
```

## DB 설계

```
member 1 ──< game_board 1 ──< question
                         1 ──< play_record 1 ──< stage_log
```

- 모든 FK에 `ON DELETE CASCADE`: 판을 지우면 문제와 기록도 함께 지워집니다.
- `game_board.share_code`는 UNIQUE입니다. 헷갈리는 글자(0, O, 1, I, L)를 뺀 8자리를 `SecureRandom`으로 만듭니다.
- 틀린 횟수 합계는 `wrong_count = wrong_count + #{count}`로 SQL 안에서 더해서, 요청이 동시에 와도 값이 빠지지 않습니다.
- 끝난 시각은 `finished_at IS NULL`일 때만 기록해서, 성공 QR을 두 번 찍어도 처음 기록이 남습니다.

## 실행하기 (VS Code)

1. VS Code로 이 폴더를 열고, 오른쪽 아래에 뜨는 추천 확장(Java, Spring Boot)을 설치합니다.
2. **F5**를 누르거나 터미널에서 실행합니다.

```bash
./mvnw spring-boot:run
```

3. http://localhost:8080 에 접속합니다.

DB 설치는 필요 없습니다. dev 프로필은 H2 파일 DB(`./data/`)를 씁니다.

| 주소 | 내용 |
|---|---|
| http://localhost:8080 | 관리 사이트 |
| http://localhost:8080/swagger-ui.html | 게임 API 문서 |
| http://localhost:8080/h2-console | 개발 DB 보기 (JDBC URL: `jdbc:h2:file:./data/santa`, 사용자 `sa`) |
| http://localhost:8080/actuator/health | 서버 상태 |

배포와 똑같은 환경(앱 + MySQL)으로 띄우려면 Docker Desktop을 켜고 실행합니다.

```bash
docker compose up --build
```

## 테스트

```bash
./mvnw test
```

| 테스트 | 확인하는 것 |
|---|---|
| `GameBoardDaoTest` | MyBatis SQL이 H2에서 실제로 동작하는지, 컬럼 이름 변환, 생성 키 |
| `PlayRecordServiceTest` | 단계별 걸린 시간, 통계, 중복 종료, 다른 판이나 다른 회원의 접근 차단 (시각을 고정한 Clock 사용) |
| `WebFlowTest` | 로그인 필요 페이지, 입력 검증 오류, CSRF, 403, 게임 API의 JSON과 에러 형식 |
| `TimeFormatTest` | 시간 표시 형식 |

## 게임 API

| 메서드 | 주소 | 설명 |
|---|---|---|
| GET | `/api/boards/{shareCode}` | 판 설정 (공간, 비밀번호, 선물 위치, 직접 만든 퀴즈) |
| POST | `/api/boards/{shareCode}/plays` | 플레이 시작 `{"mode":"together"}` → `{"playId":1}` |
| POST | `/api/boards/{shareCode}/plays/{playId}/stages` | 단계 통과 `{"stage":"maze","wrongCount":2}` |
| POST | `/api/boards/{shareCode}/plays/{playId}/finish` | 게임 끝 |

에러는 `{"status":404,"title":"Not Found","detail":"게임 판을 찾을 수 없습니다: ..."}` 형식(ProblemDetail)으로 답합니다.

## 배포

앱은 Docker 이미지 하나로 어디서나 실행됩니다. 배포 서비스에 아래 환경변수만 넣으면 됩니다.

| 환경변수 | 예 |
|---|---|
| `DB_URL` | `jdbc:mysql://호스트:3306/santa?serverTimezone=Asia/Seoul&characterEncoding=UTF-8` |
| `DB_USERNAME`, `DB_PASSWORD` | MySQL 계정 |
| `PORT` | 배포 서비스가 정해 주면 자동으로 사용 (기본 8080) |

`SPRING_PROFILES_ACTIVE=prod`는 Dockerfile에 들어 있습니다. 테이블은 서버가 처음 뜰 때 Flyway가 만듭니다.

예: Render(앱, Docker) + 관리형 MySQL
1. MySQL을 하나 만들고 접속 주소, 계정, 비밀번호를 받아 둡니다.
2. Render에서 New → Web Service → 이 GitHub 저장소를 고르면 Dockerfile을 알아서 찾습니다.
3. Environment에 위 환경변수를 넣고, Health Check Path를 `/actuator/health`로 정합니다.
4. 배포가 끝나면 `https://...onrender.com` 주소가 생깁니다. 게임의 QR 카메라는 HTTPS에서만 동작하는데, 배포 서비스가 HTTPS를 붙여 줍니다.

push할 때마다 GitHub Actions(`.github/workflows/ci.yml`)가 테스트와 Docker 이미지 빌드를 자동으로 확인합니다.

## 다음 단계

- [ ] 게임(QRgame)을 이 서버의 `/game/`에 넣고, localStorage 대신 게임 API를 쓰도록 연결
- [ ] 판 상세 화면에서 게임 링크 QR 코드 보여 주기
