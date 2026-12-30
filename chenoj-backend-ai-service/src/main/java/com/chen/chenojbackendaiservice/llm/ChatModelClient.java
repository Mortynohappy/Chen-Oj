package com.chen.chenojbackendaiservice.llm;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.chen.chenojbackendaiservice.config.AiConfig;
import com.chen.chenojbackendaiservice.model.dto.AiChatMessage;
import com.chen.chenojbackendcommon.common.ErrorCode;
import com.chen.chenojbackendcommon.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * 调用 OpenAI 兼容协议的 Chat Completions 接口，支持流式（SSE）返回。
 */
@Slf4j
@Component
public class ChatModelClient {

    private static final MediaType JSON_MEDIA_TYPE = MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(180, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();

    @Resource
    private AiConfig aiConfig;

    /**
     * 流式调用，每收到一段文本就回调 onDelta
     */
    public void streamChat(List<AiChatMessage> messages, Consumer<String> onDelta) {
        checkApiKey();
        Request request = buildRequest(buildPayload(messages, true));
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String body = response.body() == null ? "" : response.body().string();
                log.error("AI 接口调用失败 status={} body={}", response.code(), body);
                throw new BusinessException(ErrorCode.API_REQUEST_ERROR, "AI 服务调用失败（" + response.code() + "）");
            }
            if (response.body() == null) {
                throw new BusinessException(ErrorCode.API_REQUEST_ERROR, "AI 服务返回为空");
            }
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(response.body().byteStream(), StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith("data:")) {
                    continue;
                }
                String data = line.substring(5).trim();
                if (data.isEmpty()) {
                    continue;
                }
                if ("[DONE]".equals(data)) {
                    break;
                }
                String content = extractDeltaContent(data);
                if (StringUtils.isNotEmpty(content)) {
                    onDelta.accept(content);
                }
            }
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.API_REQUEST_ERROR, "AI 服务通信失败：" + e.getMessage());
        }
    }

    private String extractDeltaContent(String data) {
        try {
            JSONObject obj = JSONUtil.parseObj(data);
            JSONArray choices = obj.getJSONArray("choices");
            if (choices == null || choices.isEmpty()) {
                return null;
            }
            JSONObject delta = choices.getJSONObject(0).getJSONObject("delta");
            return delta == null ? null : delta.getStr("content");
        } catch (Exception e) {
            log.warn("解析 AI 流式响应失败: {}", data, e);
            return null;
        }
    }

    private JSONObject buildPayload(List<AiChatMessage> messages, boolean stream) {
        JSONArray messageArray = new JSONArray();
        for (AiChatMessage message : messages) {
            JSONObject item = new JSONObject();
            item.set("role", message.getRole());
            item.set("content", message.getContent());
            messageArray.add(item);
        }
        JSONObject payload = new JSONObject();
        payload.set("model", aiConfig.getModel());
        payload.set("stream", stream);
        payload.set("temperature", aiConfig.getTemperature());
        payload.set("max_tokens", aiConfig.getMaxTokens());
        payload.set("messages", messageArray);
        return payload;
    }

    private Request buildRequest(JSONObject payload) {
        String baseUrl = aiConfig.getBaseUrl();
        if (StringUtils.isBlank(baseUrl)) {
            baseUrl = "https://api.deepseek.com";
        }
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        RequestBody body = RequestBody.create(JSON_MEDIA_TYPE, payload.toString());
        return new Request.Builder()
                .url(baseUrl + "/chat/completions")
                .header("Authorization", "Bearer " + aiConfig.getApiKey())
                .header("Accept", "text/event-stream")
                .post(body)
                .build();
    }

    private void checkApiKey() {
        if (StringUtils.isBlank(aiConfig.getApiKey())) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,
                    "AI 服务未配置 API Key，请设置环境变量 AI_API_KEY 后重启 ai-service");
        }
    }
}