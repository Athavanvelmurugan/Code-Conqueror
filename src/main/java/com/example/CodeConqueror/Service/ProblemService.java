package com.example.CodeConqueror.Service;

import com.example.CodeConqueror.Entity.*;
import com.example.CodeConqueror.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ProblemService {
    @Autowired
    private ProblemRepository problemRepository;

    public List<Problem> getAllProblems() {
        return problemRepository.findAll();
    }

    public List<Problem> filterByCategory(String category) {
        return problemRepository.findByCategory(category);
    }

    public List<Problem> filterByDifficulty(String difficulty) {
        return problemRepository.findByDifficulty(difficulty);
    }

    public List<Problem> filterByCategoryAndDifficulty(String category, String difficulty) {
        return problemRepository.findByCategoryAndDifficulty(category, difficulty);
    }

    public Optional<Problem> getProblemById(Long id) {
        return problemRepository.findById(id);
    }
}
