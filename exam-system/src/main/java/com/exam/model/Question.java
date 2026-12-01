package com.exam.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.*;

@Entity @Getter @Setter @NoArgsConstructor
public class Question {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(length = 1000) private String text;
    @ElementCollection(fetch = FetchType.EAGER) @CollectionTable(name = "question_options") @OrderColumn
    private List<String> options = new ArrayList<>();
    private int correctIndex;
    private int marks = 1;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "exam_id") @JsonIgnore private Exam exam;
}
