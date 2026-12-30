package com.chen.chenojbackendjudgeservice.judge.codesandbox.impl;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.chen.chenojbackendcommon.common.ErrorCode;
import com.chen.chenojbackendcommon.exception.BusinessException;
import com.chen.chenojbackendjudgeservice.judge.codesandbox.CodeSandbox;
import com.chen.model.codesandbox.ExecuteCodeRequest;
import com.chen.model.codesandbox.ExecuteCodeResponse;
import org.apache.commons.lang3.StringUtils;

/*
* 远程代码沙箱(实际调用接口的沙箱)
* */
public class RemoteCodeSandbox implements CodeSandbox {

    private static final String AUTH_REQUEST_HEADER = "auth";

    private static final String AUTH_REQUEST_SECRET = "secretKey";

    @Override
    public ExecuteCodeResponse executeCode(ExecuteCodeRequest executeCodeRequest) {
        System.out.println("远程代码沙箱");
        // todo 需替换配置
        String url = "http:///executeCode";
        String json = JSONUtil.toJsonStr(executeCodeRequest);
        String responseStr = HttpUtil.createPost(url)
                .header(AUTH_REQUEST_HEADER, AUTH_REQUEST_SECRET)
                .body(json)
                .execute()
                .body();
        if (StringUtils.isBlank(responseStr)) {
            throw new BusinessException(ErrorCode.API_REQUEST_ERROR, "executeCode remoteSandbox error, message = " + responseStr);
        }
        return JSONUtil.toBean(responseStr, ExecuteCodeResponse.class);
    }
}
