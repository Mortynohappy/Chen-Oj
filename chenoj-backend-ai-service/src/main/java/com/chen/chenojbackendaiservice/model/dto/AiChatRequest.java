package com.chen.chenojbackendaiservice.model.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class AiChatRequest implements Serializable {

    private Long questionId;

    private String language;

    private String code;

    /** 对话历史，最后一条应为本次用户提问 */
    private List<AiChatMessage> messages;

    /** hint(只给方向) / stuck(分步提示) / explain(解释错误) / free(自由提问) */
    private String mode;

    private static final long serialVersionUID = 1L;
}