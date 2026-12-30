package com.chen.chenojbackendaiservice.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiQuotaVO {

    private long used;

    private long limit;

    private long remaining;
}