package com.exam.controller;

import com.exam.model.*;
import com.exam.repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController @RequestMapping("/api") @RequiredArgsConstructor
public class ExamController {
    private final ExamRepository exams;
    private final QuestionRepository questions;
    private final AttemptRepository attempts;
    private final CategoryRepository categories;

    private static ResponseStatusException bad(String m) { return new ResponseStatusException(HttpStatus.BAD_REQUEST, m); }
    private Exam exam(Long id) { return exams.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Exam not found")); }

    private static Map<String, Object> dto(Exam e) {
        return Map.of("id", e.getId(), "title", e.getTitle(), "category", Objects.toString(e.getCategory(), "General"),
                "durationMinutes", e.getDurationMinutes(), "passMarks", e.getPassMarks(),
                "questionCount", e.getQuestions().size(),
                "totalMarks", e.getQuestions().stream().mapToInt(Question::getMarks).sum());
    }
    private static void check(Question q) {
        if (q.getText() == null || q.getText().isBlank()) throw bad("Question text required");
        if (q.getOptions() == null || q.getOptions().size() < 2) throw bad("At least 2 options required");
        if (q.getCorrectIndex() < 0 || q.getCorrectIndex() >= q.getOptions().size()) throw bad("Invalid correct option");
        if (q.getMarks() < 1) q.setMarks(1);
    }

    @GetMapping("/exams")
    public List<Map<String, Object>> list() { return exams.findAll().stream().map(ExamController::dto).toList(); }

    @PostMapping("/admin/exams")
    public Map<String, Object> create(@RequestBody Exam e) {
        if (e.getTitle() == null || e.getTitle().isBlank()) throw bad("Title required");
        if (e.getDurationMinutes() < 1) throw bad("Duration must be at least 1 minute");
        String cat = (e.getCategory() == null || e.getCategory().isBlank()) ? "General" : e.getCategory();
        Category c = categories.findByNameIgnoreCase(cat).orElseThrow(() -> bad("Unknown category"));
        e.setCategory(c.getName());
        e.setId(null);
        return dto(exams.save(e));
    }
    @PutMapping("/admin/exams/{id}")
    public Map<String, Object> update(@PathVariable Long id, @RequestBody Exam in) {
        Exam e = exam(id);
        if (in.getTitle() == null || in.getTitle().isBlank()) throw bad("Title required");
        if (in.getDurationMinutes() < 1) throw bad("Duration must be at least 1 minute");
        int total = e.getQuestions().stream().mapToInt(Question::getMarks).sum();
        if (in.getPassMarks() < 0 || (total > 0 && in.getPassMarks() > total))
            throw bad("Passing marks must be between 0 and total marks (" + total + ")");
        Category c = categories.findByNameIgnoreCase(in.getCategory() == null ? "General" : in.getCategory())
                .orElseThrow(() -> bad("Unknown category"));
        e.setTitle(in.getTitle()); e.setCategory(c.getName());
        e.setDurationMinutes(in.getDurationMinutes()); e.setPassMarks(in.getPassMarks());
        return dto(exams.save(e));
    }

    @DeleteMapping("/admin/exams/{id}") @Transactional
    public void delete(@PathVariable Long id) { attempts.deleteByExamId(id); exams.delete(exam(id)); }

    @GetMapping("/admin/exams/{id}/questions")
    public List<Question> adminQuestions(@PathVariable Long id) { return exam(id).getQuestions(); }

    @PostMapping("/admin/exams/{id}/questions")
    public Question addQuestion(@PathVariable Long id, @RequestBody Question q) {
        check(q); q.setId(null); q.setExam(exam(id));
        return questions.save(q);
    }

    @PutMapping("/admin/questions/{id}")
    public Question editQuestion(@PathVariable Long id, @RequestBody Question in) {
        Question q = questions.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found"));
        check(in);
        q.setText(in.getText()); q.setOptions(in.getOptions()); q.setCorrectIndex(in.getCorrectIndex()); q.setMarks(in.getMarks());
        return questions.save(q);
    }

    @DeleteMapping("/admin/questions/{id}")
    public void deleteQuestion(@PathVariable Long id) { questions.deleteById(id); }
}
