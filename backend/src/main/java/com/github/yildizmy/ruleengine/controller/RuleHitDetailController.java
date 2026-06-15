package com.github.yildizmy.ruleengine.controller;

import com.github.yildizmy.ruleengine.dto.response.RuleHitDetailResponse;
import com.github.yildizmy.ruleengine.service.RuleHitDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rule-hits")
@RequiredArgsConstructor
public class RuleHitDetailController {

    private final RuleHitDetailService ruleHitDetailService;

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<Page<RuleHitDetailResponse>> findByUserId(
            @PathVariable Long userId, Pageable pageable) {
        return ResponseEntity.ok(ruleHitDetailService.findByUserId(userId, pageable));
    }

    @GetMapping("/user/{userId}/latest")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<List<RuleHitDetailResponse>> findByUserIdLatest(@PathVariable Long userId) {
        return ResponseEntity.ok(ruleHitDetailService.findByUserIdLatest(userId));
    }

    @GetMapping("/rule/{ruleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<RuleHitDetailResponse>> findByRuleId(
            @PathVariable Long ruleId, Pageable pageable) {
        return ResponseEntity.ok(ruleHitDetailService.findByRuleId(ruleId, pageable));
    }
}
