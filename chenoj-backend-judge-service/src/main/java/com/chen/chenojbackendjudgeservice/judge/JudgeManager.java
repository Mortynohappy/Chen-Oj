package com.chen.chenojbackendjudgeservice.judge;


import com.chen.chenojbackendjudgeservice.judge.strategy.DefaultJudgeStrategy;
import com.chen.chenojbackendjudgeservice.judge.strategy.JavaLanguageJudgeStrategy;
import com.chen.chenojbackendjudgeservice.judge.strategy.JudgeContext;
import com.chen.chenojbackendjudgeservice.judge.strategy.JudgeStrategy;
import com.chen.model.codesandbox.JudgeInfo;
import com.chen.model.entity.QuestionSubmit;
import org.apache.xmlbeans.impl.xb.xsdschema.Public;
import org.springframework.stereotype.Service;

/*
* 判题管理(简化使用)
* */
@Service
public class JudgeManager {
    /*
    * 执行判题
    * */
    public JudgeInfo doJudge(JudgeContext judgeContext){
        QuestionSubmit questionSubmit = judgeContext.getQuestionSubmit();
        String language = questionSubmit.getLanguage();
        JudgeStrategy judgeStrategy;
        if (language.equals("java")){
            judgeStrategy = new JavaLanguageJudgeStrategy();
        }else {
            judgeStrategy = new DefaultJudgeStrategy();
        }
        return judgeStrategy.doJudge(judgeContext);
    }
}
