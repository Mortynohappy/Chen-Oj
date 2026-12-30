package com.chen.chenojbackendjudgeservice.judge.service;


import com.chen.model.entity.QuestionSubmit;

/*
* 判题服务
* */
public interface JudgeService {
    /*
    * 判题
    * */
    QuestionSubmit doJudge(long questionSubmitId);
}
