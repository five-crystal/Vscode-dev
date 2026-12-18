# 고운집인테리어 고객관리 시스템 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 구글시트 3개(고객/연락기록/시공기록)를 대체하는 Spring Boot + JSP + MyBatis + MySQL 웹앱.

**Architecture:** 단일 Spring Boot WAR 앱(내장 Tomcat+Jasper). 기능별 패키지(customer, log, csvimport, config). MyBatis XML 매퍼, 서비스에서 트랜잭션. 테스트는 H2(MySQL 모드)로 매퍼/서비스, MockMvc로 컨트롤러.

**Tech Stack:** Java 21, Spring Boot 3.3.x, mybatis-spring-boot-starter 3.0.x, tomcat-embed-jasper, jakarta.servlet.jsp.jstl, spring-boot-starter-security, spring-boot-starter-validation, commons-csv 1.11, mysql-connector-j, H2(test), Maven.

**Spec:** `docs/superpowers/specs/2026-12-18-customer-management-design.md`

## Global Constraints
- 패키지 루트 `com.gounjip.crm`, 패키징 `war`, Eclipse에서 Maven 프로젝트로 import 가능해야 함 (Maven Wrapper 포함).
- DB: `gounjip_crm`, utf8mb4. 스키마는 `src/main/resources/schema.sql` (`CREATE TABLE IF NOT EXISTS`), `spring.sql.init.mode=always`.
- 모든 화면 문구는 한국어. 인코딩 UTF-8.
- 진행상황/문의경로 드롭다운 값은 `application.yml`의 `crm.statuses`, `crm.sources` 리스트 (임시값: 진행상황 = 신규문의, 상담중, 견적발송, 계약, 시공중, 시공완료, 보류, 취소 / 문의경로 = 네이버폼, 전화, 소개, 블로그, 기타).
- 로그인 계정은 `application.yml`의 `crm.admin.username`/`crm.admin.password` (기본 admin / changeme).
- 최종수정일(`updated_at`)은 고객 저장, 연락기록·시공기록 추가 시 자동 갱신.

## Review Focus
1. 구글시트에서 내려받은 CSV: UTF-8 BOM, 날짜 형식 `2025. 3. 4`, `2025-03-04`, `2025/03/04`, `2025. 3. 4 오후 2:30:00`, 빈 칸 → 모두 파싱되거나 null, 한 줄 실패가 전체를 멈추지 않음(실패 행 번호 보고).
2. 다음연락예정일 없이 연락기록 추가 → 고객의 기존 연락예정일은 그대로 유지.
3. 연락처 검색: `010-1234-5678` 저장된 고객을 `01012345678`로도 찾음 (하이픈 제거 비교).
4. 고객 삭제 시 연락기록·시공기록도 함께 삭제 (FK ON DELETE CASCADE).
5. 한글 입력 폼 저장 후 깨지지 않음 (POST 인코딩) — 컨트롤러 테스트에서 한글 값 왕복 확인.

---

### Task 1: 프로젝트 뼈대 + 스키마

**Files:**
- Create: `pom.xml`, `mvnw`/`.mvn` (wrapper), `.gitignore`
- Create: `src/main/java/com/gounjip/crm/CrmApplication.java` (extends `SpringBootServletInitializer`)
- Create: `src/main/resources/application.yml`, `src/main/resources/schema.sql`
- Create: `src/test/resources/application-test.yml` (H2 `jdbc:h2:mem:crm;MODE=MySQL;DATABASE_TO_LOWER=TRUE`)
- Test: `src/test/java/com/gounjip/crm/CrmApplicationTests.java`

schema.sql 테이블:
- `customer(id BIGINT AUTO_INCREMENT PK, received_date DATE, case_number VARCHAR(100), phone VARCHAR(50), address VARCHAR(300), inquiry_source VARCHAR(50), status VARCHAR(50), next_contact_date DATE, property_info TEXT, request_note TEXT, naver_form_no VARCHAR(50), subcontractor VARCHAR(200), special_note TEXT, updated_at DATETIME)`
- `contact_log(id PK, customer_id FK CASCADE, contacted_at DATETIME, method VARCHAR(50), content TEXT, next_contact_date DATE)`
- `construction_log(id PK, customer_id FK CASCADE, logged_at DATETIME, content TEXT)`

- [ ] Step 1: `CrmApplicationTests.contextLoads()` (`@SpringBootTest @ActiveProfiles("test")`) 작성
- [ ] Step 2: `./mvnw test` → 실패 확인 (pom 없음)
- [ ] Step 3: pom/설정/스키마 작성
- [ ] Step 4: `./mvnw test` → PASS
- [ ] Step 5: Commit "Scaffold Spring Boot project and schema"

### Task 2: 고객 매퍼

**Files:**
- Create: `customer/Customer.java` (위 컬럼에 대응하는 POJO, `LocalDate`/`LocalDateTime`)
- Create: `customer/CustomerSearch.java` (`String keyword`, `String status`)
- Create: `customer/CustomerMapper.java`, `src/main/resources/mapper/CustomerMapper.xml`
- Test: `customer/CustomerMapperTest.java` (`@MybatisTest` + test 프로필, `@AutoConfigureTestDatabase(replace=NONE)`)

**Interfaces — Produces:**
- `void insert(Customer c)` (useGeneratedKeys → c.id)
- `Customer findById(long id)`
- `void update(Customer c)`
- `void delete(long id)`
- `List<Customer> search(CustomerSearch s)` — keyword는 phone(하이픈 제거 비교: `REPLACE(phone,'-','') LIKE`), address, case_number, special_note 대상, status 일치 필터, `received_date DESC, id DESC` 정렬
- `List<Customer> findDueOn(LocalDate date)` — next_contact_date = date
- `List<Customer> findOverdue(LocalDate today)` — next_contact_date < today 이고 status NOT IN ('시공완료','취소')
- `void touch(long id, LocalDateTime now)` — updated_at만 갱신
- `void updateNextContactDate(long id, LocalDate date)`

- [ ] Step 1: 테스트 — insert 후 findById 값 일치; search keyword "01012345678"가 phone "010-1234-5678" 찾음; status 필터; findDueOn/findOverdue(취소 상태 제외)
- [ ] Step 2: 실패 확인
- [ ] Step 3: 구현
- [ ] Step 4: PASS
- [ ] Step 5: Commit

### Task 3: 기록 매퍼 + CustomerService

**Files:**
- Create: `log/ContactLog.java`, `log/ConstructionLog.java`, `log/ContactLogMapper.java`(+xml), `log/ConstructionLogMapper.java`(+xml)
- Create: `customer/CustomerService.java`
- Test: `customer/CustomerServiceTest.java` (`@SpringBootTest @Transactional`, test 프로필)

**Interfaces — Produces (CustomerService, 모두 `Clock` 주입받아 now 계산):**
- `long create(Customer c)` — receivedDate null이면 오늘, updatedAt=now
- `void update(Customer c)` — updatedAt=now
- `void delete(long id)`
- `Customer get(long id)` (없으면 `NoSuchElementException`)
- `List<Customer> search(CustomerSearch s)`, `List<Customer> dueToday()`, `List<Customer> overdue()`
- `void addContactLog(ContactLog log)` — contactedAt null이면 now; log.nextContactDate != null이면 고객 next_contact_date 갱신; touch
- `void addConstructionLog(ConstructionLog log)` — loggedAt null이면 now; touch
- `List<ContactLog> contactLogs(long customerId)`, `List<ConstructionLog> constructionLogs(long customerId)` — 최신순
- `void deleteContactLog(long id)`, `void deleteConstructionLog(long id)`
- Mapper 메서드: `insert`, `findByCustomerId(long)`, `delete(long)` (두 매퍼 동일 이름)

- [ ] Step 1: 테스트 — 다음예정일 있는 연락기록 추가 시 고객 next_contact_date 변경 + updated_at 갱신; 다음예정일 없는 기록은 기존 날짜 유지(Review Focus 2); 고객 delete 시 기록도 사라짐(Review Focus 4); 기록 최신순 정렬
- [ ] Step 2: 실패 확인 → Step 3: 구현 → Step 4: PASS → Step 5: Commit

### Task 4: 로그인

**Files:**
- Create: `config/SecurityConfig.java`, `config/CrmProperties.java` (`@ConfigurationProperties("crm")`: admin.username, admin.password, statuses, sources)
- Create: `src/main/webapp/WEB-INF/views/login.jsp`
- Test: `config/SecurityConfigTest.java` (MockMvc)

폼 로그인 `/login`, 성공 시 `/customers`, InMemoryUserDetailsManager(`{noop}` 아님 — 시작 시 BCrypt 인코딩), 정적 `/css/**` 허용. 응답/요청 UTF-8 (`server.servlet.encoding.force=true`).

- [ ] Step 1: 테스트 — 비로그인 `/customers` → `/login` 리다이렉트; admin/changeme formLogin 성공; 틀린 비밀번호 실패
- [ ] Step 2–5: 실패 확인 → 구현 → PASS → Commit

### Task 5: 화면 (목록/상세/등록/수정)

**Files:**
- Create: `customer/CustomerController.java`
- Create: `src/main/webapp/WEB-INF/views/layout/header.jspf`, `footer.jspf`
- Create: `views/customer/list.jsp`, `detail.jsp`, `form.jsp`
- Create: `src/main/resources/static/css/app.css` (반응형, 휴대폰 폭에서 표 → 카드)
- Test: `customer/CustomerControllerTest.java` (`@SpringBootTest @AutoConfigureMockMvc @WithMockUser`, test 프로필)

라우트:
- `GET /` → redirect `/customers`
- `GET /customers?keyword=&status=` → list (model: customers, dueToday, overdue, statuses)
- `GET /customers/new`, `POST /customers` → redirect `/customers/{id}`
- `GET /customers/{id}` → detail (model: customer, contactLogs, constructionLogs, statuses, sources)
- `GET /customers/{id}/edit`, `POST /customers/{id}` → redirect detail
- `POST /customers/{id}/delete` → redirect list (확인창 JS)
- `POST /customers/{id}/contact-logs`, `POST /customers/{id}/construction-logs`, `POST /customers/{id}/contact-logs/{logId}/delete`, `POST /customers/{id}/construction-logs/{logId}/delete` → redirect detail
- 날짜 바인딩 `@DateTimeFormat(iso=DATE)`, 일시는 `datetime-local`
- 상세 화면에서 연락예정일 지난 경우 빨간색 표시

- [ ] Step 1: 테스트 — 목록 model에 dueToday/overdue 존재; POST 생성(한글 주소 "서울시 강남구") → 상세에서 같은 값(Review Focus 5); 연락기록 POST 후 고객 nextContactDate 반영; 없는 id → 404
- [ ] Step 2–5: 실패 확인 → 구현 → PASS → Commit
- [ ] Step 6: `./mvnw spring-boot:run` (H2 프로필로) 후 Playwright로 로그인→등록→기록추가 스크린샷 확인

### Task 6: CSV 가져오기

**Files:**
- Create: `csvimport/CsvImportService.java`, `csvimport/ImportResult.java` (`int imported; List<String> errors`), `csvimport/FlexibleDateParser.java`, `csvimport/CsvImportController.java`, `views/import.jsp`
- Test: `csvimport/FlexibleDateParserTest.java`, `csvimport/CsvImportServiceTest.java`

**Interfaces:**
- `static LocalDate FlexibleDateParser.parseDate(String)` / `parseDateTime(String) -> LocalDateTime` — 빈 값 null, 미인식 `IllegalArgumentException`
- `ImportResult importCustomers(InputStream)`, `importContactLogs(InputStream)`, `importConstructionLogs(InputStream)` — 헤더는 시트 한글 헤더 그대로(ID, 접수일, …). 시트 ID를 그대로 customer.id로 넣어 기록 연결 유지 (ID가 숫자가 아니면 오류 행). 이미 존재하는 ID는 건너뛰고 errors에 기록. BOM 제거.
- `GET /import`, `POST /import` (multipart, type=customers|contacts|constructions)

- [ ] Step 1: 테스트 — Review Focus 1의 날짜 형식 전부; BOM 붙은 CSV 헤더 인식; 3행 중 1행 날짜 오류 → imported=2, errors에 "3행" 포함; 고객 먼저 가져온 뒤 연락기록 고객ID로 연결
- [ ] Step 2–5: 실패 확인 → 구현 → PASS → Commit

### Task 7: 설치/실행 안내

**Files:** Modify `README.md`

설치 목록(JDK 21, Eclipse IDE for Enterprise Java and Web Developers, MySQL 8 + Workbench), DB 생성 SQL, Eclipse import 방법, application.yml 비밀번호 변경, 시트 CSV 내려받아 가져오는 순서(고객 → 연락기록 → 시공기록), 진행상황 값 바꾸는 법.

- [ ] Step 1: 작성 → Step 2: `./mvnw clean package` 성공 확인 → Step 3: Commit, push
