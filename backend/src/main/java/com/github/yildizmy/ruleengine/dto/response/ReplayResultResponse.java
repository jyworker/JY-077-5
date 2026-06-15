package com.github.yildizmy.ruleengine.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReplayResultResponse {

    private Long userId;
    private Integer totalReplayed;
    private Integer hitCount;
    private Integer passedCount;
    private List<ReplayStepResponse> steps;
}
