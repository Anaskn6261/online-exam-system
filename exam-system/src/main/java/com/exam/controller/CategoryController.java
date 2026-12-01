package com.exam.controller;

import com.exam.model.Category;
import com.exam.repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController @RequestMapping("/api") @RequiredArgsConstructor
public class CategoryController {
    record Body(String name) {}
    private final CategoryRepository categories;
    private final ExamRepository exams;

    @GetMapping("/categories")
    public List<Category> list() { return categories.findAll(); }

    @PostMapping("/admin/categories")
    public Category add(@RequestBody Body b) {
        if (b.name() == null || b.name().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name required");
        String n = b.name().trim();
        if (categories.findByNameIgnoreCase(n).isPresent()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category already exists");
        Category c = new Category(); c.setName(n);
        return categories.save(c);
    }

    @DeleteMapping("/admin/categories/{id}")
    public void delete(@PathVariable Long id) {
        Category c = categories.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));
        if (exams.existsByCategory(c.getName())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category is used by exams");
        categories.delete(c);
    }
}
