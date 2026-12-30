package com.chen.chenojbackendjudgeservice.judge.codesandbox.impl;

import com.chen.chenojbackendjudgeservice.judge.codesandbox.CodeSandbox;

import com.chen.model.codesandbox.ExecuteCodeRequest;
import com.chen.model.codesandbox.ExecuteCodeResponse;
import com.chen.model.codesandbox.JudgeInfo;
import com.chen.model.enums.JudgeInfoMessageEnum;
import com.chen.model.enums.QuestionSubmitStatusEnum;

import java.util.List;

/*
* 示例代码沙箱(仅为了跑通业务流程)
* */
public class ExampleCodeSandbox implements CodeSandbox {
    @Override
    public ExecuteCodeResponse executeCode(ExecuteCodeRequest executeCodeRequest) {
        List<String> inputList = executeCodeRequest.getInputList();
        String code = executeCodeRequest.getCode();
        String language = executeCodeRequest.getLanguage();

        ExecuteCodeResponse executeCodeResponse = new ExecuteCodeResponse();
        executeCodeResponse.setOutputList(inputList);
        executeCodeResponse.setMessage("测试执行成功");
        executeCodeResponse.setStatus(QuestionSubmitStatusEnum.SUCCEED.getValue());
        JudgeInfo judgeInfo = new JudgeInfo();
        judgeInfo.setMessage(JudgeInfoMessageEnum.ACCEPTED.getText());
        judgeInfo.setMemory(100L);
        judgeInfo.setTime(100L);
        executeCodeResponse.setJudgeInfo(judgeInfo);
        return executeCodeResponse;
    }
}
