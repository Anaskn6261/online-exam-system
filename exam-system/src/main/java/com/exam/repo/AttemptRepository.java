package com.exam.repo;
import com.exam.model.Attempt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AttemptRepository extends JpaRepository<Attempt, Long> {
    List<Attempt> findByUserEmailAndSubmittedTrueOrderBySubmitTimeDesc(String email);
    List<Attempt> findByExamIdAndSubmittedTrueOrderByScoreDescSubmitTimeAsc(Long examId);
    List<Attempt> findBySubmittedTrueOrderBySubmitTimeDesc();
    void deleteByExamId(Long examId);
}
