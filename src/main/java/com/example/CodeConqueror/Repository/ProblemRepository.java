package com.example.CodeConqueror.Repository;

import com.example.CodeConqueror.Entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProblemRepository extends JpaRepository<Problem, Long> {
    List<Problem> findByCategory(String category);
    List<Problem> findByDifficulty(String difficulty);
    List<Problem> findByCategoryAndDifficulty(String category, String difficulty);
}
