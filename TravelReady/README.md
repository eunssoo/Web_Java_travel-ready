# TravelReady
## 확장판 빠른 시작

1. 기존 DB에서 여행 등록까지 됐다면 같은 계정으로 [03_checklist_post.sql](db/03_checklist_post.sql)만 한 번 실행한다. 기존 데이터는 유지된다. 새 DB라면 01 → 02 → 03 순서다. 내 여행 간 복사만 사용하면 03은 필요 없다.
2. 아래 실행 환경 절차에 따라 새 Eclipse 작업 공간에서 프로젝트를 가져온다. 기존 프로젝트와 이름과 배포 경로가 같으므로 Tomcat에는 한 버전만 등록한다. 기존 DB 환경 변수를 확인하고 서버를 시작한다.
3. 로그인 후 **내 여행 → 상세 → 내 다른 여행에서 가져오기** 또는 **준비물 선택해 공유하기**를 누른다. 공개 글은 상단 **공유 게시판**에서 찾는다.

### 구현 순서와 변경 파일

Java 경로는 src/main/java/com/travelready, 화면 경로는 src/main/webapp 기준이다.

| 구분 | 파일 | 역할 |
|---|---|---|
| 1단계 수정 | dao/ChecklistDAO.java | 내 여행 항목 조회에서 같은 Connection을 재사용하도록 메서드 추가 |
| 1단계 추가 | dao/TransferDAO.java | 대상 여행 번호와 로그인 회원을 함께 검사하고 저장 중 행 잠금 |
| 두 단계 공통 추가 | controller/TransferController.java, service/TransferService.java | 화면 요청, 선택 번호 검증, 중복 처리, 저장과 롤백 |
| 공통 수정 | framework/HandlerMapping.java, framework/DispatcherServlet.java | .do 경로와 허용 메서드 등록, 로그인 검사 및 기존 POST 토큰 검사 적용 |
| 공통 수정 | controller/TravelDetailController.java, WEB-INF/views/travel/detail.jsp | 진입 링크와 가져오기 결과 1회 표시 |
| 1단계 및 공통 추가 | WEB-INF/views/transfer/ 아래 copy.jsp, start.jspf, end.jspf, items.jspf | 원본 여행 선택, 페이지 공통 부분, 준비물 체크박스 |
| 2단계 추가 | db/03_checklist_post.sql, dao/PostDAO.java, vo/PostVO.java | 게시글과 항목 저장, 검색과 상세 조회 |
| 2단계 추가 | WEB-INF/views/transfer/ 아래 write.jsp, list.jsp, detail.jsp | 게시, 검색, 공개 항목 선택 |
| 2단계 수정 | include/topMenu.jsp, README.md | 메뉴와 사용 안내 |

### 요청 흐름과 결정 사항

- GET /checklist/copy.do에서 현재 여행을 제외한 내 여행을 선택한다. 날짜 제한은 없다. POST로 원본·대상 번호와 선택 번호만 받는다. 회원 ID는 세션에서 얻고 이름은 DB에서 다시 읽는다. 타인 소유, 같은 여행, 빈 선택, 다른 목록의 번호가 섞인 경우 모두 저장하지 않는다.
- GET/POST /post/write.do에서 내 여행의 선택 항목만 게시한다. CHECKLIST_POST는 작성자·제목·국가·도시·작성일을 저장한다. CHECKLIST_POST_SEQ가 글 번호를 발급한다. CHECKLIST_POST_ITEM은 글 번호와 글 안의 순번을 복합 기본키로 쓴다. 원본 여행 번호와 완료 상태는 공개하지 않는다. 게시 후 원본을 지워도 글은 유지된다. 게시글 수정·삭제 화면은 이번 범위에 없다.
- GET /post/list.do에서 모든 회원의 글을 최신순으로 본다. 국가와 도시를 공백으로 이어 부분 검색한다. GET /post/detail.do로 글을 열고 POST /post/copy.do로 선택한 항목을 내 여행에 저장한다. 공개 항목 번호는 해당 글 안에서만 조회한다.
- 두 가져오기 모두 앞뒤 공백을 제거한 이름이 같으면 제외한다. 영문 대소문자는 구분한다. 한 번에 선택한 항목끼리도 적용한다. 기존 완료 상태는 유지하고 새 항목만 ChecklistDAO.insertDefaults로 0을 저장한다. 직접 추가는 기존대로 중복 가능하다.
- 게시글과 항목 저장, 가져오기 각각 한 트랜잭션이다. 일부 저장에서 오류가 나면 전체를 롤백한다.

### 두 계정으로 확인하기

| 순서 | 테스트 | 기대 결과 |
|---|---|---|
| 1 | A 계정으로 국내·해외 여행을 만들고 국내에 충전기, 개인 메모를 추가한다. 충전기를 완료한다. 해외에는 물을 추가하고 국내에도 물을 추가한다. | 기본 항목은 국내 5개, 해외 6개다. |
| 2 | 해외 상세에서 국내를 선택해 충전기와 물만 가져온다. | 충전기는 미완료로 추가되고 물은 중복 안내가 나온다. 개인 메모는 복사되지 않는다. |
| 3 | 같은 선택을 반복하고 결과 화면을 새로고침한다. | 추가 0개, 기존 항목 유지, 새로고침으로 재저장되지 않는다. |
| 4 | 국내에서 제목을 입력하고 일본·오사카로 충전기와 물만 게시한 뒤 테스트용 국내 여행을 삭제한다. | 게시글에는 두 이름만 남는다. |
| 5 | B 계정으로 여행을 만들고 일본, 오사카, 일본 오사카를 각각 검색한다. 해당 글에서 충전기만 가져온다. | B 여행에 미완료 충전기만 추가된다. |
| 6 | B 계정에서 A의 남은 여행 번호를 개인 복사 원본 또는 저장 대상으로 지정하거나 게시 원본으로 지정한다. | 요청 거절, 양쪽 여행과 글 수 유지 |
| 7 | 항목을 선택하지 않거나 유효한 번호와 없는 번호를 함께 제출한다. 로그아웃 후 게시판을 연다. | 선택 오류 시 전체 미저장, 로그아웃 시 로그인 화면 이동 |

확장판은 Java 21 및 Tomcat 11 Jasper로 JSP 16개를 컴파일했다. H2 2.3.232 Oracle 호환 모드에서 서비스와 JDBC 동작 19개를 확인했다. 두 번째 항목 저장을 강제로 실패시켜 게시와 복사 모두 롤백되는지도 확인했다. 실제 Oracle과 브라우저를 연결한 실행은 위 절차로 확인한다.


여행 일정을 등록하고 여행별 준비물을 관리하는 JSP·Servlet 웹 애플리케이션이다. 국내여행을 등록하면 기본 준비물 5개, 해외여행을 등록하면 6개가 추가된다.

| 영역 | 기능 |
|---|---|
| 회원 | 회원가입, 로그인, 로그아웃, 내 정보 조회 |
| 여행 | 등록, 목록 조회, 상세 조회, 수정, 삭제 |
| 준비물 | 유형별 기본 준비물 생성, 추가, 삭제, 완료·취소, 완료 수와 전체 수 표시 |

## 실행 환경

- Eclipse IDE for Enterprise Java and Web Developers, JDK 21, Apache Tomcat 11
- Oracle과 SQL Developer. 아래 절차는 `localhost:1521/FREEPDB1`에 접속한 개발 환경을 기준으로 한다.
- Oracle JDBC 드라이버와 Jakarta JSTL. 제출 ZIP의 `WEB-INF/lib`에 포함되어 있다.

### 1. Eclipse 프로젝트 가져오기

1. 새 작업 공간에서 **File → Import → General → Existing Projects into Workspace → Select root directory**을 연다. 저장소에서 압축을 푼 뒤 `.project`가 있는 `TravelReady` 폴더를 선택하고 `TravelReady`를 가져온다.
2. **Window → Preferences → Java → Installed JREs**에서 JDK 21을 등록한다. **Server → Runtime Environments**에서 Tomcat 11을 추가하고 설치 경로와 JDK를 지정한다. 프로젝트의 **Properties → Project Facets → Runtimes**에서 해당 런타임을 선택한다.
3. 프로젝트의 `src/main/webapp/WEB-INF/lib`에 아래 JAR 파일 세 개가 포함돼 있는지 확인한다. 모두 있으면 가져온 프로젝트에서 바로 사용한다.

| 파일 | 용도 |
|---|---|
| `ojdbc11.jar` | Oracle JDBC |
| `jakarta.servlet.jsp.jstl-api-3.0.2.jar` | Jakarta JSTL API |
| `jakarta.servlet.jsp.jstl-3.0.1.jar` | Jakarta JSTL 구현 |

이미 같은 이름의 프로젝트가 열려 있다면 **File → Switch Workspace → Other…**에서 별도 작업 공간을 열어 제출 프로젝트를 가져온다. 처음 빌드할 때 Java 소스에서 `build/classes`가 생성된다. 교수님이 JAR 포함 여부를 따로 지정한 경우 그 제출 형식을 따른다.

### 2. Oracle 준비

SQL Developer에서 앱이 사용할 계정으로 접속한다. 예시 설정은 사용자 `hr`, 호스트 `localhost`, 포트 `1521`, 서비스 이름 `FREEPDB1`이다.

- 빈 스키마에서 처음 설정한다면 [01_member.sql](db/01_member.sql), [02_travel_checklist.sql](db/02_travel_checklist.sql) 순서로 실행한다. 새 계정을 사용할 경우 스키마에 테이블과 시퀀스를 만들 수 있는 권한 및 테이블스페이스 할당량이 필요하다.
- 기존에 앱에서 여행 등록을 확인한 스키마라면 기존 테이블·시퀀스와 데이터를 사용한다. 일부만 만들어 둔 경우 현재 스키마에서 빠진 구문만 실행한다.

두 SQL 파일은 `MEMBER`, `TRAVEL`, `CHECKLIST` 테이블을 구성한다. 두 번째 파일은 시퀀스 두 개와 외래키 인덱스 두 개도 생성한다.

### 3. 서버 실행

Eclipse **Servers**에서 Tomcat을 열고 **Open launch configuration → Environment**에 다음 값을 설정한다. SQL Developer에서 연결을 확인한 값과 맞춘다.

| 변수 | 현재 환경의 값 |
|---|---|
| `TRAVELREADY_DB_URL` | `jdbc:oracle:thin:@//localhost:1521/FREEPDB1` |
| `TRAVELREADY_DB_USER` | `hr` |
| `TRAVELREADY_DB_PASSWORD` | 위 Oracle 계정의 비밀번호를 로컬 실행 설정에 입력 |

URL을 비워 두면 `jdbc:oracle:thin:@//localhost:1521/FREEPDB1`에 접속한다. 다른 Oracle 서비스에 연결할 때는 `TRAVELREADY_DB_URL`에 해당 JDBC 주소를 입력한다. 브라우저에서 만드는 TravelReady 회원 계정은 앱이 DB에 접속할 때 사용하는 Oracle 계정과 별도로 `MEMBER`에 저장된다.

프로젝트를 **Run As → Run on Server**로 실행하거나 기존 Tomcat을 재시작한다. 기본 설정이면 브라우저에서 `http://localhost:8080/TravelReady/`를 연다.

## 수업 예제에서 적용한 구조

| 수업 예제 | TravelReady에서 읽을 파일과 역할 |
|---|---|
| `framework/HandlerMapping.java` | URL을 Controller에 연결한다. TravelReady에서는 같은 URL에 GET과 POST가 있어 메서드도 함께 구분한다. |
| `controller/Controller.java` | `handleRequest(request, response)`가 화면 경로나 이동할 주소를 반환한다. GET·POST를 따로 처리하는 기존 메서드도 같은 반환 규칙을 사용한다. |
| `framework/DispatcherServlet.java` | Controller가 반환한 JSP 경로로 `forward`한다. `redirect:`가 붙으면 다음 페이지 주소를 `Location`으로 보내며 저장 성공 후 `303`을 사용한다. |
| `jsp:include` | `include/topMenu.jsp`와 `include/footer.jsp`를 불러온다. 로그인 여부에 따라 상단 메뉴를 바꾸고 로그아웃은 POST 버튼으로 처리한다. |
| `resources/css/layout.css`, `board.css` | 수업의 배치·표 스타일을 여행 화면에 적용한다. |

### 코드 학습 1단계 · 내 여행 목록

1. `topMenu.jsp`에서 **내 여행**을 누르면 브라우저가 `GET /travel/list.do`를 요청한다.
2. `DispatcherServlet`이 요청 경로를 얻고 로그인 상태를 확인한다. `HandlerMapping`에서 이 URL의 GET에 연결된 `TravelListController`를 고른다.
3. `TravelListController`가 로그인한 회원의 아이디로 `TravelService`에 목록을 요청한다. `TravelDAO`는 그 회원의 여행을 조회해 `TravelVO` 목록으로 만든다.
4. Controller가 목록을 `request.setAttribute("travels", ...)`로 저장하고 `/WEB-INF/views/travel/list.jsp`를 반환한다. Servlet이 JSP로 전달하면 `c:forEach`가 여행별 행을 화면에 그린다.

다음으로 `TravelWriteController.submit()`을 읽으면, 등록 성공 때 Controller가 `redirect:` 주소를 반환하고 브라우저가 상세 화면 GET을 새로 요청하는 흐름을 볼 수 있다.

Java 소스는 `src/main/java/com/travelready/`, 화면은 `src/main/webapp/`, DB 생성 SQL은 `db/`에 있다.

## 기존 수업 코드 반영본의 검증 기록

- 수업 코드 반영본을 Java 21로 컴파일했다. 회원가입·로그인·내 정보, 여행 등록·조회·수정·삭제, 준비물 요청, 로그아웃 등 요청과 응답 26개 항목을 모의 Servlet·JDBC에서 확인했다.
- JSP include, CSS 경로, 로그인·로그아웃 폼의 연결을 소스에서 확인했다.
- 실제 Tomcat·Oracle 실행은 아래 순서로 확인할 수 있다.

## 새 작업 공간에서 실행 확인

위의 Eclipse 가져오기, Oracle 준비, 서버 실행을 순서대로 마친 뒤 아래 동작을 확인한다. 삭제는 새로 만든 테스트 여행으로 확인한다.

| 확인할 동작 | 기대 결과 |
|---|---|
| 회원가입 → 로그인 → 내 정보 | 가입한 아이디·이름·이메일이 표시된다. |
| 로그인 상태에서 홈 및 여행 화면 열기 | 공통 메뉴에 홈·내 여행·공유 게시판·내 정보·로그아웃이 나타난다. 홈에서 로그아웃하면 홈·로그인·회원가입이 나타난다. |
| 국내·해외 테스트 여행 등록 → 내 여행 → 상세 | 본인 여행이 목록에 나오고, 상세에 국내 5개·해외 6개의 기본 준비물이 표시된다. |
| 같은 이름의 준비물 두 개 추가 → 하나를 완료·취소·삭제 | 선택한 항목만 바뀌고 완료 수와 전체 수가 갱신된다. |
| 여행 유형 수정 | 여행 유형이 바뀌며 기존 준비물과 완료 상태가 유지된다. |
| 준비물이 있는 테스트 여행 삭제 | 여행 목록에서 사라지고 소속 준비물도 삭제된다. |
| 계정 A의 여행 상세 주소를 계정 B로 열기 | 여행 정보가 표시되지 않는다. |
| 로그아웃 후 내 정보나 여행 상세 주소 열기 | 로그인 화면으로 이동한다. |

여행과 기본 준비물의 롤백은 모의 JDBC에서 준비물 저장 중 오류를 재현해 확인했다. 실제 Oracle에서 오류를 재현할 때는 테스트용 스키마와 데이터를 사용한다.

## 참고

- 수업 예제 `Mission-WEB-MVC`, 교안 `01_Servlet`, `00_JDBC_21XE.pdf`
- [Apache Tomcat 버전과 Java 요구사항](https://tomcat.apache.org/whichversion.html)
- [Oracle Database Free 서비스 이름과 접속 방법](https://docs.oracle.com/en/database/oracle/oracle-database/26/xeinl/connecting-to-oracle-ai-database-free.html)
