package com.meiocode.hihousing.ai.dto;

import com.meiocode.hihousing.ai.enums.RequestMode;

public record IntentInstruction(
        RequestMode intent,
        String instruction
) {
}
