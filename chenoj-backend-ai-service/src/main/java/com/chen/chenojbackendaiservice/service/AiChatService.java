package com.chen.chenojbackendaiservice.service;

import cn.hutool.json.JSONUtil;
import com.chen.chenojbackendaiservice.client.AiQuestionClient;
import com.chen.chenojbackendaiservice.config.AiConfig;
import com.chen.chenojbackendaiservice.llm.ChatModelClient;
import com.chen.chenojbackendaiservice.model.dto.AiChatMessage;
import com.chen.chenojbackendaiservice.model.dto.AiChatRequest;
import com.chen.chenojbackendaiservice.model.vo.AiQuotaVO;
import com.chen.chenojbackendcommon.common.ErrorCode;
import com.chen.chenojbackendcommon.exception.BusinessException;
import com.chen.model.entity.Question;
import com.chen.model.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.MediaType;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class AiChatService {

    private static final long SSE_TIMEOUT_MILLIS = 180_000L;
    private static final MediaType TEXT_PLAIN_UTF8 = new MediaType("text", "plain", StandardCharsets.UTF_8);

    @Resource
    private AiQuestionClient aiQuestionClient;

    @Resource
    private PromptBuilder promptBuilder;

    @Resource
    private ChatModelClient chatModelClient;

    @Resource
    private AiQuotaService aiQuotaService;

    @Resource
    private AiConfig aiConfig;

    @Resource(name = "aiExecutor")
    private ThreadPoolTaskExecutor aiExecutor;

    public AiQuotaVO getQuota(User loginUser) {
        return aiQuotaService.getQuota(loginUser.getId());
    }

    /**
     * 非流式：一次性返回完整回答，方便 curl 调试
     */
    public String chat(AiChatRequest request, User loginUser) {
        validate(request);
        aiQuotaService.checkAndIncrement(loginUser.getId());
        List<AiChatMessage> messages = buildMessages(request);
        StringBuilder sb = new StringBuilder();
        chatModelClient.streamChat(messages, sb::append);
        return sb.toString();
    }

    /**
     * 流式：SSE 逐段推送
     */
    public SseEmitter chatStream(AiChatRequest request, User loginUser) {
        validate(request);
        aiQuotaService.checkAndIncrement(loginUser.getId());
        final List<AiChatMessage> messages = buildMessages(request);
        final SseEmitter emitter = new SseEmitter(SSE_TIMEOUT_MILLIS);

        aiExecutor.execute(() -> {
            try {
                chatModelClient.streamChat(messages, delta -> sendEvent(emitter, "message",
                        JSONUtil.toJsonStr(Collections.singletonMap("content", delta))));
                sendEvent(emitter, "done", "{}");
                emitter.complete();
            } catch (Exception e) {
                log.error("AI 流式对话失败", e);
                try {
                    String msg = e.getMessage() == null ? "AI 服务异常" : e.getMessage();
                    sendEvent(emitter, "error",
                            JSONUtil.toJsonStr(Collections.singletonMap("message", msg)));
                } catch (Exception ignored) {
                    // 客户端可能已断开
                }
                emitter.complete();
            }
        });
        return emitter;
    }

    /**
     * 拼装模型输入：system(规则 + 题目 + 当前代码) + 最近若干轮历史
     */
    private List<AiChatMessage> buildMessages(AiChatRequest request) {
        Question question = aiQuestionClient.getQuestionById(request.getQuestionId());
        if (question == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "题目不存在");
        }
        String systemPrompt = promptBuilder.buildSystemPrompt(
                question, request.getLanguage(), request.getCode(), request.getMode());

        List<AiChatMessage> result = new ArrayList<>();
        result.add(new AiChatMessage("system", systemPrompt));

        List<AiChatMessage> history = request.getMessages();
        if (history != null) {
            int maxHistory = aiConfig.getMaxHistory() == null ? 10 : aiConfig.getMaxHistory();
            int start = Math.max(0, history.size() - maxHistory);
            for (int i = start; i < history.size(); i++) {
                AiChatMessage message = history.get(i);
                if (message == null || StringUtils.isBlank(message.getContent())) {
                    continue;
                }
                // 只允许 user / assistant，防止前端注入 system 角色
                String role = "assistant".equals(message.getRole()) ? "assistant" : "user";
                String content = message.getContent();
                if (content.length() > 4000) {
                    content = content.substring(0, 4000) + "\n...(过长已截断)";
                }
                result.add(new AiChatMessage(role, content));
            }
        }
        return result;
    }

    private void validate(AiChatRequest request) {
        if (request == null || request.getQuestionId() == null || request.getQuestionId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "questionId 不能为空");
        }
        if (request.getMessages() == null || request.getMessages().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "messages 不能为空");
        }
        AiChatMessage last = request.getMessages().get(request.getMessages().size() - 1);
        if (last == null || StringUtils.isBlank(last.getContent())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请输入你的问题");
        }
        if (request.getCode() != null && request.getCode().length() > 100_000) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "代码过长");
        }
    }

    private void sendEvent(SseEmitter emitter, String eventName, String json) {
        try {
            emitter.send(SseEmitter.event().name(eventName).data(json, TEXT_PLAIN_UTF8));
        } catch (Exception e) {
            throw new RuntimeException("SSE 发送失败", e);
        }
    }
}