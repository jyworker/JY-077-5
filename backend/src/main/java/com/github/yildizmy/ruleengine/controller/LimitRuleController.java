package com.github.yildizmy.ruleengine.controller;

import com.github.yildizmy.dto.response.CommandResponse;
import com.github.yildizmy.ruleengine.dto.request.LimitRuleRequest;
import com.github.yildizmy.ruleengine.dto.response.LimitRuleResponse;
import com.github.yildizmy.ruleengine.service.LimitRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/limit-rules")
@RequiredArgsConstructor
public class LimitRuleController {

    private final LimitRuleService limitRuleService;

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LimitRuleResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(limitRuleService.findById(id));
    }

    @GetMapping("/name/{ruleName}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LimitRuleResponse> findByRuleName(@PathVariable String ruleName) {
        return ResponseEntity.ok(limitRuleService.findByRuleName(ruleName));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<LimitRuleResponse>> findAll(Pageable pageable) {
        return ResponseEntity.ok(limitRuleService.findAll(pageable));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<Page<LimitRuleResponse>> findActive(Pageable pageable) {
        return ResponseEntity.ok(limitRuleService.findActive(pageable));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CommandResponse> create(@Valid @RequestBody LimitRuleRequest request) {
        final Long id = limitRuleService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(CommandResponse.builder().id(id).build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> update(@PathVariable Long id, @Valid @RequestBody LimitRuleRequest request) {
        limitRuleService.update(id, request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        limitRuleService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> activate(@PathVariable Long id) {
        limitRuleService.activate(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        limitRuleService.deactivate(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/cache/refresh")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> refreshCache() {
        limitRuleService.refreshCache();
        return ResponseEntity.ok().build();
    }
}
