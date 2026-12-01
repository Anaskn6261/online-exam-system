package com.exam.controller;

import com.exam.model.Attempt;
import com.exam.repo.AttemptRepository;
import com.exam.service.AttemptService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.*;

@RestController @RequestMapping("/api") @RequiredArgsConstructor
public class AttemptController {
    private final AttemptService service;
    private final AttemptRepository attempts;

    private static Map<String, Object> row(Attempt a) {
        return Map.of("student", a.getUser().getName(), "exam", a.getExam().getTitle(), "score", a.getScore(),
                "total", a.getTotal(), "passed", a.isPassed(), "submitTime", a.getSubmitTime().toString());
    }

    @PostMapping("/attempts/start/{examId}")
    public Map<String, Object> start(@PathVariable Long examId, Principal p) { return service.start(p.getName(), examId); }

    @PostMapping("/attempts/{id}/submit")
    public Map<String, Object> submit(@PathVariable Long id, @RequestBody Map<String, Integer> answers, Principal p) {
        return service.submit(p.getName(), id, answers);
    }

    @GetMapping("/attempts/my")
    public List<Map<String, Object>> mine(Principal p) {
        return attempts.findByUserEmailAndSubmittedTrueOrderBySubmitTimeDesc(p.getName()).stream().map(AttemptController::row).toList();
    }

    @GetMapping("/attempts/leaderboard/{examId}")
    public List<Map<String, Object>> leaderboard(@PathVariable Long examId) {
        return attempts.findByExamIdAndSubmittedTrueOrderByScoreDescSubmitTimeAsc(examId).stream()
                .limit(10).map(AttemptController::row).toList();
    }

    @GetMapping("/admin/results")
    public List<Map<String, Object>> all() {
        return attempts.findBySubmittedTrueOrderBySubmitTimeDesc().stream().map(AttemptController::row).toList();
    }
}
