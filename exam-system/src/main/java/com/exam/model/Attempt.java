package com.exam.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.*;

@Entity @Getter @Setter @NoArgsConstructor
public class Attempt {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY) private User user;
    @ManyToOne(fetch = FetchType.LAZY) private Exam exam;
    private LocalDateTime startTime;
    private LocalDateTime submitTime;
    private int score;
    private int total;
    private boolean passed;
    private boolean submitted;
    @ElementCollection(fetch = FetchType.EAGER) @CollectionTable(name = "attempt_answers")
    @MapKeyColumn(name = "question_id") @Column(name = "selected_option")
    private Map<Long, Integer> answers = new HashMap<>();
}
