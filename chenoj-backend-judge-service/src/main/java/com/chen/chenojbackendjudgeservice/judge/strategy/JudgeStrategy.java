package com.chen.chenojbackendjudgeservice.judge.strategy;


import com.chen.model.codesandbox.JudgeInfo;

/*
* 判题策略
* */
public interface JudgeStrategy {
    /*
    * 执行判题
    * */
    JudgeInfo doJudge(JudgeContext judgeContext);
}
