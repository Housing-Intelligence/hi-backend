package com.meiocode.hihousing.ai.dto;

import com.meiocode.hihousing.ai.enums.RequestMode;

public record IntentResult(
        RequestMode intent,
        String content
) {
}
