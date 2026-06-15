package com.github.yildizmy.ruleengine.controller;

import com.github.yildizmy.ruleengine.dto.request.RuleReplayRequest;
import com.github.yildizmy.ruleengine.dto.response.ReplayResultResponse;
import com.github.yildizmy.ruleengine.dto.response.RuleConflictLogResponse;
import com.github.yildizmy.ruleengine.service.RuleConflictLogService;
import com.github.yildizmy.ruleengine.tool.RuleConflictReplayTool;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/rule-replay")
@RequiredArgsConstructor
public class RuleReplayController {

    private final RuleConflictReplayTool replayTool;
    private final RuleConflictLogService conflictLogService;

    @PostMapping("/user")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ReplayResultResponse> replayUserHistory(@Valid @RequestBody RuleReplayRequest request) {
        return ResponseEntity.ok(replayTool.replayUserHistory(request));
    }

    @GetMapping("/report")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> generateConflictReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endTime) {
        return ResponseEntity.ok(replayTool.generateConflictReport(startTime, endTime));
    }

    @GetMapping("/conflicts")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<RuleConflictLogResponse>> findAllConflicts(Pageable pageable) {
        return ResponseEntity.ok(conflictLogService.findAll(pageable));
    }

    @GetMapping("/conflicts/rule/{ruleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<RuleConflictLogResponse>> findConflictsByRuleId(
            @PathVariable Long ruleId, Pageable pageable) {
        return ResponseEntity.ok(conflictLogService.findByRuleId(ruleId, pageable));
    }
}
