package com.github.yildizmy.ruleengine.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RuleReplayRequest {

    @NotNull
    private Long userId;

    @NotNull
    private Instant startTime;

    @NotNull
    private Instant endTime;
}
