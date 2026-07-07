# Spring Boot @Async 실습 문제

---

## 1. 학습 목표

- `@EnableAsync` 와 `@Async` 어노테이션의 역할을 이해한다.
- 커스텀 스레드 풀(`ThreadPoolTaskExecutor`)을 직접 설정할 수 있다.
- **반환값 없는 비동기(void)** 와 **CompletableFuture 반환 비동기** 의 차이를 설명할 수 있다.
- 동기 호출과 비동기 호출의 차이를 로그와 응답 시간으로 직접 확인한다.

---

## 2. 작성 파일 목록

| 파일 | 패키지 | 설명 |
|------|--------|------|
| `AsyncConfig.java` | `config` | 비동기 활성화 및 스레드 풀 설정 |
| `AsyncService.java` | `service` | 비동기/동기 메서드 구현 |
| `AsyncController.java` | `controller` | REST API 엔드포인트 제공 |

> 세 파일을 **순서대로** 작성하세요. Config → Service → Controller

---

## 3. 파일별 요구사항

---

### 3-1. AsyncConfig.java

**요구사항**

- 클래스에 `@Configuration`, `@EnableAsync` 를 붙인다.
- `"taskExecutor"` 이름의 `Executor` Bean 을 등록한다.
- 스레드 풀 설정값은 아래 표를 따른다.

| 속성 | 값 |
|------|----|
| corePoolSize | `2` |
| maxPoolSize | `5` |
| queueCapacity | `100` |
| threadNamePrefix | `"async-"` |

**작성할 코드**

```java
package com.sk.skala.myapp.config;

// TODO: 필요한 import 를 추가하세요

@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        // TODO 1: ThreadPoolTaskExecutor 객체를 생성하세요
        // TODO 2: corePoolSize, maxPoolSize, queueCapacity, threadNamePrefix 를 설정하세요
        // TODO 3: executor.initialize() 를 호출하세요
        // TODO 4: executor 를 반환하세요
    }
}
```

> **힌트**
> - `@EnableAsync` 가 없으면 `@Async` 어노테이션이 **무시**됩니다.
> - `threadNamePrefix` 를 설정하면 로그에서 비동기 스레드를 쉽게 구분할 수 있습니다.

---

### 3-2. AsyncService.java

**요구사항**

메서드 3개를 작성합니다.

| 메서드 | 반환 타입 | 어노테이션 | 대기 시간 |
|--------|-----------|-----------|-----------|
| `asyncMethodWithoutReturn(String message)` | `void` | `@Async` | 2초 |
| `asyncMethodWithReturn(String message)` | `CompletableFuture<String>` | `@Async("taskExecutor")` | 3초 |
| `syncMethod(String message)` | `String` | 없음 | 2초 |

**작성할 코드**

```java
package com.sk.skala.myapp.service;

// TODO: 필요한 import 를 추가하세요

@Slf4j
@Service
public class AsyncService {

    // 메서드 1: 반환값 없는 비동기
    @Async
    public void asyncMethodWithoutReturn(String message) {
        log.info("비동기 시작 - Thread: {}, Message: {}", Thread.currentThread().getName(), message);
        // TODO 1: Thread.sleep(2000) 으로 2초 대기하세요 (InterruptedException 처리 포함)
        log.info("비동기 완료 - Thread: {}, Message: {}", Thread.currentThread().getName(), message);
    }

    // 메서드 2: CompletableFuture 반환 비동기
    @Async("taskExecutor")
    public CompletableFuture<String> asyncMethodWithReturn(String message) {
        log.info("비동기(반환) 시작 - Thread: {}, Message: {}", Thread.currentThread().getName(), message);
        // TODO 2: Thread.sleep(3000) 으로 3초 대기하세요 (InterruptedException 처리 포함)
        // TODO 3: result 변수에 "처리 완료: " + message 를 저장하세요
        log.info("비동기(반환) 완료 - Thread: {}, Result: {}", Thread.currentThread().getName(), result);
        // TODO 4: CompletableFuture.completedFuture(result) 를 반환하세요
    }

    // 메서드 3: 동기 (비교용)
    public String syncMethod(String message) {
        log.info("동기 시작 - Thread: {}, Message: {}", Thread.currentThread().getName(), message);
        // TODO 5: Thread.sleep(2000) 으로 2초 대기하세요 (InterruptedException 처리 포함)
        // TODO 6: "동기 처리 완료: " + message 를 반환하세요
    }
}
```

> **힌트**
> - `InterruptedException` 처리는 `Thread.currentThread().interrupt()` 를 호출하는 방식을 사용합니다.
> - `@Async("taskExecutor")` 에서 Bean 이름이 실제 등록된 이름과 다르면 오류가 발생합니다.
> - `@Async` 는 **같은 클래스 내부에서 자기 자신을 호출하면 동작하지 않습니다** (Spring 프록시 방식 동작).

---

### 3-3. AsyncController.java

**요구사항**

엔드포인트 3개를 작성합니다.

| HTTP | URL | 호출 메서드 | 설명 |
|------|-----|------------|------|
| GET | `/api/void?message=` | `asyncMethodWithoutReturn` | 즉시 응답, 백그라운드 처리 |
| GET | `/api/future?message=` | `asyncMethodWithReturn` | 비동기 처리 결과를 응답 |
| GET | `/api/sync?message=` | `syncMethod` | 처리 완료 후 응답 (블로킹) |

**작성할 코드**

```java
package com.sk.skala.myapp.controller;

// TODO: 필요한 import 를 추가하세요

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AsyncController {

    private final AsyncService asyncService;

    // 엔드포인트 1: GET /api/void
    @GetMapping("/void")
    public String callAsyncVoid(@RequestParam String message) {
        log.info("Controller 시작 - Thread: {}", Thread.currentThread().getName());
        // TODO 1: asyncService.asyncMethodWithoutReturn(message) 를 호출하세요
        log.info("Controller 즉시 반환 - Thread: {}", Thread.currentThread().getName());
        // TODO 2: "비동기 작업이 시작되었습니다." 문자열을 반환하세요
    }

    // 엔드포인트 2: GET /api/future
    @GetMapping("/future")
    public CompletableFuture<String> callAsyncFuture(@RequestParam String message) {
        log.info("Controller 시작 - Thread: {}", Thread.currentThread().getName());
        // TODO 3: asyncService.asyncMethodWithReturn(message) 결과를 반환하세요
    }

    // 엔드포인트 3: GET /api/sync
    @GetMapping("/sync")
    public String callSync(@RequestParam String message) {
        log.info("Controller 시작 (동기) - Thread: {}", Thread.currentThread().getName());
        // TODO 4: asyncService.syncMethod(message) 결과를 반환하세요
    }
}
```

> **힌트**
> - `/api/void` 는 비동기 메서드를 호출한 뒤 **기다리지 않고 바로 문자열을 반환**합니다.
> - `/api/future` 는 `CompletableFuture<String>` 을 그대로 반환하면 Spring이 자동으로 처리합니다.

---

## 4. 실행 및 결과 확인

### 애플리케이션 시작

```bash
./mvnw spring-boot:run
```

### API 테스트

터미널에서 아래 명령을 하나씩 실행하고 **응답 시간**과 **콘솔 로그**를 비교하세요.

**① 동기 호출** — 2초 블로킹 후 응답
```bash
curl -w "\n 응답시간: %{time_total}s\n" "http://localhost:8080/api/sync?message=hello"
```

**② void 비동기 호출** — 즉시 응답, 로그는 2초 후 출력
```bash
curl -w "\n 응답시간: %{time_total}s\n" "http://localhost:8080/api/void?message=hello"
```

**③ CompletableFuture 비동기 호출** — 별도 스레드에서 처리 후 응답
```bash
curl -w "\n 응답시간: %{time_total}s\n" "http://localhost:8080/api/future?message=hello"
```

### 확인해야 할 로그 패턴

`/api/void` 호출 시 콘솔에서 아래 패턴을 확인하세요.

```
[nio-8080-exec-1] Controller 시작
[nio-8080-exec-1] Controller 즉시 반환     ← 컨트롤러는 즉시 반환
[async-1        ] 비동기 시작              ← 별도 스레드에서 실행!
[async-1        ] 비동기 완료
```

`/api/sync` 호출 시에는 **모든 로그의 스레드 이름이 동일**해야 합니다.

```
[nio-8080-exec-1] Controller 시작 (동기)
[nio-8080-exec-1] 동기 시작               ← 같은 스레드
[nio-8080-exec-1] 동기 완료               ← 같은 스레드
```
