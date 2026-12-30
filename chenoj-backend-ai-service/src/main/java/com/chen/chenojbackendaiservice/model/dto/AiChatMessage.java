package com.chen.chenojbackendaiservice.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiChatMessage implements Serializable {

    /** 仅支持 user / assistant */
    private String role;

    private String content;

    private static final long serialVersionUID = 1L;
}