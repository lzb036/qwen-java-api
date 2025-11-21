package com.demo.smartmeeting.service;

import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.demo.smartmeeting.pojo.Param;

import jakarta.servlet.http.HttpSession;
import reactor.core.publisher.Flux;

public interface ChatService {
    Flux<GenerationResult> streamChatAi(Param param, HttpSession session) throws NoApiKeyException, InputRequiredException;
}
