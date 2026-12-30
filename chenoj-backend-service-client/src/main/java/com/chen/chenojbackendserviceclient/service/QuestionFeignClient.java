package com.chen.chenojbackendserviceclient.service;

import com.chen.model.entity.Question;
import com.chen.model.entity.QuestionSubmit;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
* @author Administrator
* @description 针对表【question(题目)】的数据库操作Servicer
* @createDate 2026-07-19 19:08:10
*/
@FeignClient(name = "chenoj-backend-question-service", path = "/api/question/inner",contextId = "QuestionFeignClient")
public interface QuestionFeignClient {

    @GetMapping("/get/id")
    Question getQuestionById(@RequestParam("questionId") long questionId);

    @GetMapping("/question_submit/get/id")
    QuestionSubmit getQuestionSubmitById(@RequestParam("questionId") long questionSubmitId);

    @PostMapping("/question_submit/update")
    boolean updateQuestionSubmitById(@RequestBody QuestionSubmit questionSubmit);

    @PostMapping("/question/update")
    boolean updateQuestionById(@RequestBody Question question);

    @PostMapping("/question/incr/accepted")
    void incrAcceptedNum(@RequestParam("questionId") long questionId);
}

