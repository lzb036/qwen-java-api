package com.demo.smartmeeting.controller;

import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.demo.smartmeeting.pojo.Param;
import com.demo.smartmeeting.service.ChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import jakarta.servlet.http.HttpSession;

@Slf4j
@RestController
@RequestMapping("/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    private final Sinks.Many<GenerationResult> sink = Sinks.many().multicast().onBackpressureBuffer();

    @PostMapping
    public void chatAi(@RequestBody Param param, HttpSession session)
            throws NoApiKeyException, InputRequiredException {
        chatService.streamChatAi(param, session).subscribe(sink::tryEmitNext);
    }

    @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<GenerationResult> stream() {
        return sink.asFlux();
    }

    @GetMapping("/end")
    public String endChat(HttpSession session) {
        session.removeAttribute("messages");
        log.info("对话结束，清空消息历史");
        return "对话已结束";
    }
}
