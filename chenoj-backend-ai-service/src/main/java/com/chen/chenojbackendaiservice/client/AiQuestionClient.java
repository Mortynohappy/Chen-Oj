package com.chen.chenojbackendaiservice.client;

import com.chen.model.entity.Question;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "chenoj-backend-question-service",
        path = "/api/question/inner",
        contextId = "aiQuestionClient")
public interface AiQuestionClient {

    @GetMapping("/get/id")
    Question getQuestionById(@RequestParam("questionId") long questionId);
}