# TravelReady

여행 계획을 등록하고 여행별 준비물 체크리스트를 관리하는 웹 프로젝트입니다.

## 프로젝트 목표

JSP, Servlet, JDBC를 활용하여 MVC와 Front Controller 구조를
직접 구현하고 웹 요청 처리 흐름을 이해합니다.

## 주요 기능

- 회원가입 및 로그인
- 여행 등록, 조회, 수정, 삭제
- 여행 유형별 기본 체크리스트 제공
- 준비물 추가, 삭제 및 완료 상태 관리
- 준비물 진행 상황 확인

## 사용 기술

- Java
- JSP / Servlet
- JDBC
- Oracle Database

## 프로젝트 문서

- [요구사항 명세서](docs/요구사항_명세서.md)
- [기능 명세서](docs/기능_명세서.md)

## 구현 현황

회원별 여행과 준비물을 관리하고, 내 다른 여행이나 공유 게시판에서 필요한 준비물만 골라 가져올 수 있습니다. 이름이 같은 항목은 건너뛰고 새 항목은 미완료로 저장합니다.

- [소스 코드](TravelReady/src/main/) / [실행 방법](TravelReady/README.md) / [Oracle SQL](TravelReady/db/)
- [발표 자료 PDF](docs/presentation/TravelReady_Presentation.pdf) / [시연 영상 2분 19초](docs/demo/TravelReady.mp4)
- [사용자 흐름도](docs/design/user-flow.png) / [확장 ERD](docs/design/erd.png) / [복사 시퀀스](docs/design/copy-sequence.png)

기존 설계 문서는 초기 기능 기준입니다. 확장판은 공유 게시판 관련 테이블 2개를 추가해 총 5개를 사용합니다. 시연 영상은 Tomcat 11과 H2 Oracle 호환 모드에서 실행한 화면을 편집했습니다.
