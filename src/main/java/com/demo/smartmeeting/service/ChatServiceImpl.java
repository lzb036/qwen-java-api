package com.demo.smartmeeting.service;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.ResultCallback;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.dashscope.utils.Constants;
import com.demo.smartmeeting.pojo.Param;
import com.demo.smartmeeting.service.ChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class ChatServiceImpl implements ChatService {

    @Override
    public Flux<GenerationResult> streamChatAi(Param param, HttpSession session)
            throws NoApiKeyException, InputRequiredException {
        Constants.apiKey = "sk-6db8feabbcba4bfdb8852b36dc8389da";
        Generation gen = new Generation();

        // 从会话中获取消息历史
        List<Message> messages = (List<Message>) session.getAttribute("messages");
        if (messages == null) {
            messages = new ArrayList<>();
            Message systemMsg = createMessage(Role.SYSTEM, "You are a helpful assistant.");
            messages.add(systemMsg);
            session.setAttribute("messages", messages);
        }

        // 添加用户消息
        Message userMsg = createMessage(Role.USER, param.getUserInput());
        messages.add(userMsg);

        // 创建参数并调用生成方法
        GenerationParam genParam = createGenerationParam(messages);
        List<Message> finalMessages = new ArrayList<>(messages); // 创建一个新的列表来存储消息
        Flux<GenerationResult> resultFlux = Flux.create(sink -> {
            try {
                gen.streamCall(genParam, new ResultCallback<GenerationResult>() {
                    @Override
                    public void onEvent(GenerationResult message) {
                        sink.next(message);
                    }

                    @Override
                    public void onError(Exception err) {
                        sink.error(err);
                    }

                    @Override
                    public void onComplete() {
                        sink.complete();
                    }
                });
            } catch (ApiException | NoApiKeyException | InputRequiredException e) {
                sink.error(e);
            }
        });

        resultFlux.doOnError(e -> {
            // 确保在发生错误时关闭AsyncContext或相关资源
            log.error("Async error occurred", e);
            session.setAttribute("error", e.getMessage());
        }).doOnComplete(() -> {
            // 确保异步请求在完成时正确清理
            log.info("Async processing completed");
        }).subscribe();


        return resultFlux;
    }

    private Message createMessage(Role role, String content) {
        return Message.builder().role(role.getValue()).content(content).build();
    }

    private GenerationParam createGenerationParam(List<Message> messages) {
        return GenerationParam.builder()
                .model("qwen-long")
                .messages(messages)  // 确保这里传入了完整的上下文
                .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                .topP(0.8)
                .incrementalOutput(true)
                .build();
    }
}
