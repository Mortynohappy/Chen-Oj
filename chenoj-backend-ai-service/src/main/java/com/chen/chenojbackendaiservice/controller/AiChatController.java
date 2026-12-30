package com.chen.chenojbackendaiservice.controller;

import com.chen.chenojbackendaiservice.model.dto.AiChatRequest;
import com.chen.chenojbackendaiservice.model.vo.AiQuotaVO;
import com.chen.chenojbackendaiservice.service.AiChatService;
import com.chen.chenojbackendcommon.common.BaseResponse;
import com.chen.chenojbackendcommon.common.ErrorCode;
import com.chen.chenojbackendcommon.common.ResultUtils;
import com.chen.chenojbackendcommon.constant.UserConstant;
import com.chen.chenojbackendcommon.exception.BusinessException;
import com.chen.model.entity.User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/")
public class AiChatController {

    @Resource
    private AiChatService aiChatService;

    /**
     * 流式对话（SSE）
     */
    @PostMapping("/chat/stream")
    public SseEmitter chatStream(@RequestBody AiChatRequest request, HttpServletRequest httpRequest) {
        User loginUser = getLoginUser(httpRequest);
        return aiChatService.chatStream(request, loginUser);
    }

    /**
     * 非流式对话（调试用）
     */
    @PostMapping("/chat")
    public BaseResponse<String> chat(@RequestBody AiChatRequest request, HttpServletRequest httpRequest) {
        User loginUser = getLoginUser(httpRequest);
        return ResultUtils.success(aiChatService.chat(request, loginUser));
    }

    /**
     * 今日剩余提问次数
     */
    @GetMapping("/quota")
    public BaseResponse<AiQuotaVO> quota(HttpServletRequest httpRequest) {
        User loginUser = getLoginUser(httpRequest);
        return ResultUtils.success(aiChatService.getQuota(loginUser));
    }

    private User getLoginUser(HttpServletRequest request) {
        Object obj = request.getSession().getAttribute(UserConstant.USER_LOGIN_STATE);
        if (!(obj instanceof User) || ((User) obj).getId() == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        return (User) obj;
    }
}