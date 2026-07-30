package com.example.simpleSSE.controller;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Controller
public class SseController {
    
    private final ExecutorService executor = Executors.newCachedThreadPool();
    
    /**
     * 메인 페이지 반환
     */
    @GetMapping("/")
    public String index() {
        return "index";
    }
    
    /**
     * SSE 연결 엔드포인트
     * 1초마다 서버 시간을 클라이언트에 전송
     */
    @SuppressWarnings("null")
    @GetMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamEvents() {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        
        executor.execute(() -> {
            try {
                int count = 0;
                while (true) {
                    count++;
                    String message = String.format("메시지 #%d - 현재 시간: %s", 
                        count, 
                        java.time.LocalDateTime.now().format(
                            java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                        )
                    );
                    
                    // 클라이언트에 데이터 전송
                    emitter.send(SseEmitter.event()
                        .data(message)
                        .name("message"));
                    
                    // 1초 대기
                    Thread.sleep(1000);
                }
            } catch (IOException e) {
                // 클라이언트 연결이 끊어진 경우
                emitter.completeWithError(e);
            } catch (InterruptedException e) {
                // 스레드가 중단된 경우
                Thread.currentThread().interrupt();
                emitter.complete();
            }
        });
        
        // 연결 완료 또는 타임아웃 시 정리
        emitter.onCompletion(() -> System.out.println("SSE 연결 완료"));
        emitter.onTimeout(() -> System.out.println("SSE 연결 타임아웃"));
        emitter.onError((e) -> System.out.println("SSE 연결 에러: " + e.getMessage()));
        
        return emitter;
    }
}
