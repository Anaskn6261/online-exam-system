package com.exam.service;

import com.exam.model.*;
import com.exam.repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@Service @RequiredArgsConstructor
public class AttemptService {
    private static final long GRACE_SECONDS = 60;
    private final AttemptRepository attempts;
    private final ExamRepository exams;
    private final UserRepository users;

    private ResponseStatusException err(HttpStatus s, String m) { return new ResponseStatusException(s, m); }

    @Transactional
    public Map<String, Object> start(String email, Long examId) {
        Exam e = exams.findById(examId).orElseThrow(() -> err(HttpStatus.NOT_FOUND, "Exam not found"));
        if (e.getQuestions().isEmpty()) throw err(HttpStatus.BAD_REQUEST, "Exam has no questions");
        Attempt a = new Attempt();
        a.setUser(users.findByEmail(email).orElseThrow());
        a.setExam(e);
        a.setStartTime(LocalDateTime.now());
        attempts.save(a);
        List<Question> qs = new ArrayList<>(e.getQuestions());
        Collections.shuffle(qs); // random question order
        return Map.of("attemptId", a.getId(), "title", e.getTitle(),
                "remainingSeconds", e.getDurationMinutes() * 60,
                "questions", qs.stream().map(q -> Map.of("id", q.getId(), "text", q.getText(),
                        "options", q.getOptions(), "marks", q.getMarks())).toList());
    }

    @Transactional
    public Map<String, Object> submit(String email, Long id, Map<String, Integer> answers) {
        Attempt a = attempts.findById(id).orElseThrow(() -> err(HttpStatus.NOT_FOUND, "Attempt not found"));
        if (!a.getUser().getEmail().equals(email)) throw err(HttpStatus.FORBIDDEN, "Not your attempt");
        if (a.isSubmitted()) throw err(HttpStatus.BAD_REQUEST, "Already submitted");
        LocalDateTime now = LocalDateTime.now();
        long allowed = a.getExam().getDurationMinutes() * 60L + GRACE_SECONDS;
        boolean late = Duration.between(a.getStartTime(), now).getSeconds() > allowed;
        int score = 0, total = 0;
        for (Question q : a.getExam().getQuestions()) {   // automatic evaluation
            total += q.getMarks();
            Integer given = late ? null : answers.get(String.valueOf(q.getId()));
            if (given != null) {
                a.getAnswers().put(q.getId(), given);
                if (given == q.getCorrectIndex()) score += q.getMarks();
            }
        }
        a.setScore(score); a.setTotal(total); a.setSubmitTime(now);
        a.setPassed(score >= a.getExam().getPassMarks()); a.setSubmitted(true);
        attempts.save(a);
        return Map.of("score", score, "total", total, "passed", a.isPassed(), "late", late);
    }
}
