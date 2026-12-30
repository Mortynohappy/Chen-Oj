package com.chen.chenojbackendjudgeservice.controller.inner;

import com.chen.chenojbackendjudgeservice.judge.service.JudgeService;
import com.chen.model.entity.QuestionSubmit;
import com.chen.chenojbackendserviceclient.service.JudgeFeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/*
 * 服务仅内部调用,不是给前端使用
 * */
@RestController()
@RequestMapping("/inner")
public class JudgeInnerController implements JudgeFeignClient {

    @Resource
    private JudgeService judgeService;

    /*
    * 判题
    * */
    @PostMapping("/do")
    @Override
    public QuestionSubmit doJudge(@RequestParam("questionSubmitId") long questionSubmitId) {
        return judgeService.doJudge(questionSubmitId);
    }
}

