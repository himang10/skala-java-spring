# Simple SSE Demo

Server-Sent Events (SSE)의 기본 메커니즘을 이해하기 위한 간단한 Spring Boot 애플리케이션입니다.

## 주요 구성

### 백엔드 (Spring Boot)
- **SimpleSseApplication.java**: 메인 애플리케이션
- **SseController.java**: SSE 엔드포인트 제공
  - `/` - 메인 페이지
  - `/sse` - SSE 스트림 엔드포인트 (1초마다 서버 시간 전송)

### 프론트엔드 (Thymeleaf + JavaScript)
- **index.html**: SSE 클라이언트 UI
  - 연결하기 버튼: SSE 연결 시작
  - 연결 끊기 버튼: SSE 연결 종료
  - 실시간 메시지 표시 영역

## SSE 동작 방식

1. **연결**: 클라이언트가 `/sse` 엔드포인트로 HTTP 연결
2. **스트리밍**: 서버가 `SseEmitter`를 통해 지속적으로 데이터 전송
3. **수신**: 클라이언트가 `EventSource` API로 이벤트 수신
4. **종료**: 클라이언트가 `close()` 호출하여 연결 종료

## 실행 방법

```bash
# Maven 빌드 및 실행
mvn spring-boot:run

# 또는 JAR 빌드 후 실행
mvn clean package
java -jar target/simple-sse-1.0.0.jar
```

## 접속

브라우저에서 `http://localhost:8080` 접속

## SSE 특징

- **단방향 통신**: 서버 → 클라이언트만 가능
- **자동 재연결**: 연결이 끊어지면 자동으로 재시도
- **텍스트 기반**: text/event-stream 형식
- **HTTP 프로토콜**: 별도 프로토콜 없이 HTTP 사용
