package com.meiocode.hihousing.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(

        @NotBlank(message = "Message content cannot be blank")
        @Size(max = 10000, message = "Message content is too long")
        String content

) {
}
