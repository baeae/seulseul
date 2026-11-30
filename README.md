# 슬슬

> 할 일 · 반복하는 일 · 챙길 날을 **늦음 / 오늘 / 슬슬 / 여유**로 나눠 "지금 슬슬 챙길 때"를 알려 주는 서비스

- 배포 주소: http://54.180.104.130
- API 문서: http://54.180.104.130/swagger-ui/index.html

<br>

## 1. 프로젝트 개요

### 프로젝트 소개
할 일 앱은 마감이 있는 일만 잘 다뤄요. 하지만 생활에는 "7일마다 화장실 청소", "매년 엄마 생일"처럼 **마감이 없는 일**이 더 많아요. 슬슬은 세 종류를 한곳에 모아 **다음에 챙길 날**을 계산하고, 오늘 기준 상태로 묶어서 보여 줘요.

### 프로젝트 목표
- 세 종류(할 일, 반복하는 일, 챙길 날)를 하나의 흐름으로 관리
- 날짜 계산 규칙을 단위 테스트로 검증
- JWT 인증, Docker, EC2 배포, CI/CD까지 직접 구성

### 주요 기능
| 기능 | 설명 |
|---|---|
| 홈 | 늦음 / 오늘 / 슬슬 / 여유로 묶고 남은 일수 순 정렬 |
| 오늘의 몫 | 밀린 일이 많아도 오늘은 최대 3개만 |
| 방금 했어 | 반복하는 일에 오늘 / 어제 / 날짜 선택으로 기록 |
| 주기 제안 | 실제 기록 간격이 설정과 20% 이상 다르면 "9일로 바꿀까요?" |
| 완료 | 할 일 완료 · 완료 취소 |
| 목록 | 제목 · 종류 검색, 10개씩 페이징 |

<br>

## 2. 요구사항 분석

### 기능 요구사항
- 이메일, 비밀번호, 닉네임으로 회원가입 (이메일 중복 불가), 로그인하면 JWT 발급
- 가입 시 기본 카테고리 4개(집안일, 차량, 업무, 경조사) 생성
- 할 일은 제목 + 마감일, 반복하는 일은 제목 + 주기(+ 마지막으로 한 날), 챙길 날은 제목 + 날짜 + 매년 여부(+ 며칠 전부터)
- 홈에서 상태별 목록과 오늘의 몫 조회
- 반복하는 일 기록 추가 · 삭제 · 이력 조회, 할 일 완료 · 취소
- 전체 · 완료 목록 검색과 페이징

### 비기능 요구사항
- **보안:** 비밀번호 BCrypt 암호화, 다른 회원의 할 일은 조회 · 수정 불가(403)
- **날짜 정확성:** "오늘"은 한국 시간(Asia/Seoul) 기준, 2월 29일도 틀리지 않음
- **일관성:** 모든 에러를 같은 형식(`status`, `code`, `detail`)으로 응답

<br>

## 3. 기술 스택

| 구분 | 기술 |
|---|---|
| Backend | Java 21, Spring Boot 4.2, Spring Data JPA, Bean Validation |
| Database | MySQL 8.4 (테스트 H2) |
| Security | Spring Security, JWT (jjwt 0.12), BCrypt |
| Frontend | React 19, Vite, React Router, Axios |
| DevOps | Docker, Docker Compose, Nginx, AWS EC2, GitHub Actions, Docker Hub |
| 문서 · 테스트 | springdoc-openapi (Swagger), JUnit 5, MockMvc |

<br>

## 4. 시스템 아키텍처

### 시스템 구성도
```mermaid
flowchart LR
    user[브라우저] -->|:80| nginx
    subgraph EC2 [AWS EC2 · Docker Compose]
        nginx[frontend<br>Nginx + React] -->|/api| backend[backend<br>Spring Boot]
        backend --> db[(db<br>MySQL)]
    end
    dev[개발자] -->|push| gh[GitHub Actions]
    gh -->|이미지 푸시| hub[Docker Hub]
    gh -->|scp · ssh| EC2
    hub -->|pull| EC2
```

### 요청 흐름도 ("방금 했어" 예시)
```
POST /api/tasks/{id}/logs  (Authorization: Bearer 토큰)
 → Nginx → JWTFilter: 토큰 검사, 회원 id를 SecurityContext에 저장 (실패 시 401)
 → TaskLogController → TaskLogService
     ① 할 일 조회 (없으면 404) → 내 할 일인지 (아니면 403)
     ② 미래 날짜면 400, 같은 날 기록 있으면 409
     ③ 마지막으로 한 날 갱신, 기록 저장
 → 201 Created
```

<br>

## 5. 데이터베이스 설계

### ERD
```mermaid
erDiagram
    member ||--o{ category : has
    member ||--o{ task : owns
    category |o--o{ task : groups
    task ||--o{ task_log : records
```

### 테이블 정의
| 테이블 | 주요 컬럼 | 제약 |
|---|---|---|
| member | id, email, password, nickname, created_at | email UNIQUE |
| category | id, member_id, name, sort_order, created_at | (member_id, name) UNIQUE |
| task | id, member_id, category_id, **type**, title, memo, due_date, completed_at, interval_days, last_done_date, event_date, yearly, remind_before_days, created_at | type: ONCE / REPEAT / DAY |
| task_log | id, task_id, done_date, memo, created_at | (task_id, done_date) UNIQUE |

세 종류는 **task 테이블 하나 + `type` 컬럼**으로 저장해요. 종류별 컬럼은 해당 종류일 때만 값이 있어요.

<br>

## 6. API 설계

### REST API 명세
| 기능 | Method | URL |
|---|---|---|
| 회원가입 · 로그인 | POST | `/api/auth/signup`, `/api/auth/login` |
| 등록 | POST | `/api/tasks` |
| 전체 목록 | GET | `/api/tasks?keyword=&type=&page=0` |
| 완료 목록 | GET | `/api/tasks/completed?page=0` |
| 상세 | GET | `/api/tasks/{taskId}` |
| 홈 · 오늘의 몫 | GET | `/api/tasks/home`, `/api/tasks/today-picks` |
| 완료 · 완료 취소 | POST · DELETE | `/api/tasks/{taskId}/completion` |
| 주기 제안 · 변경 | GET · PATCH | `/api/tasks/{taskId}/interval-suggestion`, `/interval` |
| 기록 추가 · 이력 | POST · GET | `/api/tasks/{taskId}/logs` |
| 기록 삭제 | DELETE | `/api/tasks/{taskId}/logs/{logId}` |

### API 규칙
- URL은 명사, 행동은 HTTP Method로 (완료는 `completion`을 만들고 지우는 것)
- 로그인 API를 빼면 `Authorization: Bearer <토큰>` 필요
- 엔티티 대신 DTO로 응답, 날짜는 `yyyy-MM-dd`
- 상태 코드: 200 / 201 / 400 / 401 / 403 / 404 / 409, 에러는 ProblemDetail 형식

<br>

## 7. 프로젝트 구조

### 패키지 구조
```
backend/src/main/java/com/baeae/seulseul
├── advice       전역 예외 처리
├── config       Security, CORS, Swagger, Clock
├── controller   Auth, Task, TaskLog
├── dto
├── entity       Member, Category, Task, TaskLog, TaskType, TaskStatus
├── exception    ErrorCode, BasicException
├── jwt          JWTUtil, JWTFilter
├── repository
└── service      Member, Task, TaskLog, TodayPick, IntervalSuggest
frontend/src     api, components, pages, utils
```

### 계층 구조
| 계층 | 역할 |
|---|---|
| Controller | 요청을 받아 Service 호출, DTO로 응답 (로직 없음) |
| Service | 업무 규칙, 소유자 확인, 트랜잭션 |
| Repository | DB 조회 · 저장 (JPA) |
| Entity | 종류별 날짜 계산과 상태 판정을 스스로 수행 (`nextDate`, `status`) |

<br>

## 8. 회원 인증 및 인가

- **회원가입:** 이메일 중복이면 409 → 비밀번호 BCrypt 암호화 → 회원과 기본 카테고리 4개를 한 트랜잭션으로 저장
- **로그인:** 이메일로 회원 조회 → `matches()`로 비밀번호 비교 → 회원 id와 만료 시간(24시간)만 담은 JWT 발급. 없는 이메일과 틀린 비밀번호는 같은 401 메시지
- **JWT 인증:** `OncePerRequestFilter`로 만든 필터가 헤더의 토큰을 검사하고 회원 id를 SecurityContext에 저장. 세션은 STATELESS
- **권한 처리:** `/api/auth/**`, Swagger만 허용하고 나머지는 인증 필요(없으면 401). 할 일을 번호로 찾을 때 항상 `checkOwner()`로 확인(남의 것이면 403)

<br>

## 9. 핵심 비즈니스 기능 구현

### 날짜 · 상태 규칙
| 종류 | 다음에 챙길 날 |
|---|---|
| 할 일 | 마감일 |
| 반복하는 일 | 마지막으로 한 날 + 주기 (기록 없으면 오늘) |
| 챙길 날 | 매년이면 올해 지났을 때 내년 (2/29는 평년에 2/28), 한 번이면 그 날 |

남은 일수 < 0 늦음 / = 0 오늘 / 슬슬 기준 이하 슬슬(할 일·반복 3일, 챙길 날은 설정값) / 그 밖 여유. 상태는 저장하지 않고 조회할 때 계산해요.

### CRUD 기능
- 등록(종류별 필수 항목 검사), 조회, 홈, 완료 · 완료 취소
- 기록 추가 · 삭제: 추가할 때는 더 늦은 날짜일 때만, 삭제할 때는 남은 기록 중 가장 늦은 날짜로 "마지막으로 한 날"을 다시 맞춤

### 검색 기능
`@Query`로 키워드 · 종류 · 카테고리 조건을 **값이 있을 때만** 적용 (`:keyword IS NULL OR ...`)

### 페이징 처리
`Pageable` + `PageRequest`로 10개씩, 응답은 `PagedModel`(`content` + `page`)

<br>

## 10. JPA 활용

- **엔티티 설계:** 공통 등록일은 `@MappedSuperclass` BaseEntity(`@CreationTimestamp`), 기본 생성자는 `protected`, `@Setter` 없이 `complete()`, `recordDone()` 같은 이름 있는 메서드로만 변경
- **연관관계 매핑:** Category · Task → Member, Task → Category, TaskLog → Task 모두 `@ManyToOne` 단방향
- **Lazy Loading:** 모든 연관관계를 `FetchType.LAZY`로. 소유자 확인의 `task.getMember().getId()`는 프록시가 가진 id라 추가 조회가 없음
- **Query Method:** `findByMemberId`, `existsByTaskIdAndDoneDate`, `findTopByTaskIdOrderByDoneDateDesc`, `findByMemberIdAndCompletedAtIsNotNull`
- **변경 감지:** 완료, 주기 변경 등은 `save()` 없이 트랜잭션 종료 시 UPDATE

<br>

## 11. 테스트

| 구분 | 테스트 | 내용 |
|---|---|---|
| 단위 | TaskTest (7) | 다음 날짜, 상태 경계값, 매년 반복, 2월 29일 |
| 단위 | TodayPickServiceTest (3) | 늦은 비율 순서(청소가 엔진오일보다 먼저), 최대 3개 |
| 단위 | IntervalSuggestServiceTest (4) | 간격 9·9·10·8·9 → 9일 제안, 기록 부족, 차이 20% 미만 |
| API | TaskApiTest (7, MockMvc) | 401, 403, 400, 페이징, 검색, 완료 목록 |

"오늘"을 메서드 밖에서 받게 만들어 날짜를 고정해서 테스트했고, API 테스트는 H2 메모리 DB로 돌아가요. 총 22개, `./gradlew test`

<br>

## 12. API 문서화

- springdoc-openapi로 Swagger UI 제공: `/swagger-ui/index.html`
- Authorize 버튼에 JWT를 넣고 바로 호출 가능
- Controller마다 `@Tag`(회원, 할 일, 기록), 메서드마다 `@Operation`으로 한글 설명
- 등록 API에 ONCE / REPEAT / DAY 요청 예시

<br>

## 13. Docker 적용

### Dockerfile 작성
- **backend:** 멀티 스테이지 (JDK에서 Gradle 빌드 → JRE에서 jar 실행)
- **frontend:** 멀티 스테이지 (Node에서 `npm run build` → Nginx에 dist 복사), Nginx가 `/api`를 backend로 전달

### 컨테이너 실행
```bash
cp .env.example .env    # DB_PASSWORD, JWT_SECRET 입력
docker compose up -d --build
```
- 컨테이너 3개: frontend(80), backend(8080), db(3306, 외부 미공개)
- backend · db 모두 `TZ=Asia/Seoul`, MySQL `--default-time-zone=+09:00`
- MySQL 데이터는 볼륨에 저장, backend는 db healthcheck 통과 후 시작

<br>

## 14. 배포

### AWS EC2 배포
`main`에 push하면 GitHub Actions가 자동 배포해요.
1. 백엔드 테스트 → 실패하면 중단
2. backend · frontend 이미지 빌드 → Docker Hub 푸시
3. Secrets로 `.env` 생성 → compose 파일과 함께 EC2로 전송
4. EC2에서 `docker compose pull` → `up -d`

EC2: Ubuntu, 보안 그룹 22 · 80만 허용(3306 미공개)

### 서비스 실행 확인
- [ ] `http://<EC2 주소>` 로그인 화면
- [ ] 세 종류 등록, 완료, 방금 했어
- [ ] 한국 시간 오전 9시 전에도 "며칠 전"이 맞음
- [ ] Swagger 접속
- [ ] 휴대폰 화면
- [ ] 컨테이너 재시작 후 데이터 유지

<br>

## 15. 트러블슈팅

| 문제 | 원인 | 해결 |
|---|---|---|
| 없는 주소인데 404가 아니라 403 | 에러가 `/error`로 전달되는데 Security가 `/error`를 막음 | `/error` permitAll → 진짜 원인(404)이 보임 |
| 앱 시작 시 `Access denied for user 'root'` | IntelliJ 환경 변수를 `,`로 구분해 비밀번호에 다른 값이 붙음 | `;`로 구분. DB 비밀번호를 먼저 확인해 원인을 앱 쪽으로 좁힘 |
| 오늘 차례인 반복하는 일이 오늘의 몫에서 빠짐 | 규칙이 "늦은(< 0)" 것만 포함 | `<= 0`으로 보완, 테스트 추가 |
| 등록일이 UTC로 저장 | MySQL 컨테이너 기본 시간대가 UTC | "오늘"은 `Clock`(Asia/Seoul)에서만, 컨테이너 · MySQL 시간대 설정. 00:48 KST에 날짜 계산이 맞는 것 확인 |

<br>

## 16. 프로젝트 회고

### 배운 점
- 수업 때 따라 치던 Controller → Service → Repository 흐름을 내 프로젝트에 처음부터 직접 적용해 보면서, 각 계층이 왜 나뉘어 있는지 이해하게 됐다. 특히 날짜 계산 같은 규칙은 Task 엔티티가 스스로 하게 만드니까 Service가 종류를 일일이 묻지 않아도 돼서 코드가 훨씬 단순해졌다.
- 에러 메시지를 끝까지 읽는 습관이 생겼다. `Access denied`는 DB 비밀번호가 아니라 환경 변수 구분자 문제였고, 404인데 403이 나온 건 Security가 `/error`까지 막고 있어서였다. 배포할 때 나온 `no key found`도 서버 문제가 아니라 Secret 값 문제였다. 겉으로 보이는 에러와 진짜 원인이 다를 수 있다는 걸 배웠다.
- `Long`은 `==`가 아니라 `equals`로 비교해야 한다는 것, `@Transactional` 안에서는 `save()` 없이도 값만 바꾸면 UPDATE가 나간다는 것(변경 감지)처럼 수업 때 그냥 넘어갔던 부분을 직접 겪으면서 이해했다.
- Docker, GitHub Actions, EC2를 연결해 보면서 push 한 번으로 테스트부터 배포까지 되는 흐름을 처음으로 끝까지 경험했다. 시간대(UTC)처럼 내 컴퓨터에서는 안 보이던 문제가 서버에서는 생길 수 있다는 것도 알게 됐다.

### 개선할 점
- 시간이 부족해서 카테고리 지정, 할 일 수정 · 삭제, 내 정보 조회는 기획만 하고 구현하지 못했다. 검색 API에 카테고리 조건 자리는 만들어 뒀으니 다음에 화면과 같이 붙이고 싶다.
- 화면은 "동작하는 것"을 우선으로 만들어서 디자인이나 사용성을 많이 다듬지 못했다. React는 아직 익숙하지 않아서 상태 관리나 컴포넌트 나누는 부분을 더 공부해야겠다.
- 테스트는 날짜 계산과 주요 API 위주로만 작성했다. 기록 추가 · 삭제 시 "마지막으로 한 날"이 바뀌는 부분이나 회원가입 · 로그인도 테스트를 추가하고 싶다.
- 홈 화면에서 쿼리가 몇 번 나가는지(N+1) 제대로 측정하지 못했다. 데이터가 많아졌을 때를 대비해서 SQL 개수를 확인하고 필요하면 fetch join을 적용해 보고 싶다.
- 지금은 IP 주소와 HTTP로만 접속된다. 도메인을 연결하고 HTTPS를 적용하는 것까지 해 보고 싶다.

### 향후 확장 계획
- 카테고리 지정, 할 일 수정 · 삭제
- 늦음 · 슬슬 알림 (푸시, 이메일)
- "매주 월요일" 같은 고정 반복
- 가족 공유
- 도메인과 HTTPS
