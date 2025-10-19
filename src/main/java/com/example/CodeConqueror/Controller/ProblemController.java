package com.example.CodeConqueror.Controller;

import com.example.CodeConqueror.dto.*;
import com.example.CodeConqueror.Entity.*;
import com.example.CodeConqueror.Service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/problems")
//@CrossOrigin(origins = "*")
public class ProblemController {
    @Autowired
    private ProblemService problemService;

    @GetMapping
    public ResponseEntity<ApiResponse> getAllProblems() {
        List<Problem> problems = problemService.getAllProblems();
        return ResponseEntity.ok(new ApiResponse(true, "Problems fetched successfully", problems));
    }

    @GetMapping("/filter")
    public ResponseEntity<ApiResponse> filterProblems(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String difficulty) {

        List<Problem> problems;
        if (category != null && difficulty != null) {
            problems = problemService.filterByCategoryAndDifficulty(category, difficulty);
        } else if (category != null) {
            problems = problemService.filterByCategory(category);
        } else if (difficulty != null) {
            problems = problemService.filterByDifficulty(difficulty);
        } else {
            problems = problemService.getAllProblems();
        }

        return ResponseEntity.ok(new ApiResponse(true, "Filtered problems", problems));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getProblem(@PathVariable Long id) {
        var problem = problemService.getProblemById(id);
        if (problem.isPresent()) {
            return ResponseEntity.ok(new ApiResponse(true, "Problem found", problem.get()));
        } else {
            return ResponseEntity.status(404).body(new ApiResponse(false, "Problem not found"));
        }
    }
}