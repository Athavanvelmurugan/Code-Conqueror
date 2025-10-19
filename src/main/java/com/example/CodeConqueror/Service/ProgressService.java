package com.example.CodeConqueror.Service;

import com.example.CodeConqueror.Entity.*;
import com.example.CodeConqueror.Repository.*;
import com.example.CodeConqueror.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProgressService {
    @Autowired
    private UserProgressRepository progressRepository;

    public List<UserProgress> getUserProgress(Long userId) {
        return progressRepository.findByUserId(userId);
    }

    public UserProgress updateProgress(UserProgress progress) {
        progress.setUpdatedAt(LocalDateTime.now());
        return progressRepository.save(progress);
    }

    public Optional<UserProgress> getProgress(Long userId, Long problemId) {
        return progressRepository.findByUserIdAndProblemId(userId, problemId);
    }

    public long getSolvedCount(Long userId) {
        return progressRepository.countByUserIdAndStatus(userId, "SOLVED");
    }

    public long getTotalCount(Long userId) {
        return progressRepository.countByUserId(userId);
    }
}