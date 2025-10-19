package com.example.CodeConqueror.Controller;

import com.example.CodeConqueror.dto.*;
import com.example.CodeConqueror.Entity.*;
import com.example.CodeConqueror.Service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/progress")
public class ProgressController {

    @Autowired
    private ProgressService progressService;

    @Autowired
    private UserService userService;

    @Autowired
    private ProblemService problemService;

    private Long extractUserIdFromToken(String token) {
        try {
            if (token == null || token.isEmpty()) {
                System.out.println("ERROR: Token is null or empty");
                return null;
            }

            System.out.println("Extracting userId from token: " + token);

            String decoded = new String(Base64.getDecoder().decode(token));
            System.out.println("Decoded token: " + decoded);

            String[] parts = decoded.split(":");
            if (parts.length < 1) {
                System.out.println("ERROR: Invalid token format, no colon found");
                return null;
            }

            Long userId = Long.parseLong(parts[0]);
            System.out.println("Extracted userId: " + userId);
            return userId;
        } catch (Exception e) {
            System.out.println("ERROR extracting token: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    @GetMapping("/user")
    public ResponseEntity<ApiResponse> getUserProgress(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        System.out.println("\n========== GET /progress/user ==========");
        System.out.println("Authorization header: " + authHeader);

        String token = authHeader != null && authHeader.startsWith("Bearer ")
                ? authHeader.substring(7)
                : null;

        Long userId = extractUserIdFromToken(token);

        if (userId == null) {
            System.out.println("ERROR: Could not extract userId from token");
            System.out.println("========================================\n");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, "Invalid token"));
        }

        List<UserProgress> progress = progressService.getUserProgress(userId);
        System.out.println("SUCCESS - Found " + progress.size() + " records");
        System.out.println("========================================\n");

        return ResponseEntity.ok(new ApiResponse(true, "User progress fetched", progress));
    }

    @PostMapping("/update")
    public ResponseEntity<ApiResponse> updateProgress(
            @RequestParam Long problemId,
            @RequestParam String status,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        System.out.println("\n========== POST /progress/update ==========");
        System.out.println("Authorization header: " + authHeader);
        System.out.println("Problem ID: " + problemId);
        System.out.println("Status: " + status);

        String token = authHeader != null && authHeader.startsWith("Bearer ")
                ? authHeader.substring(7)
                : null;

        Long userId = extractUserIdFromToken(token);

        if (userId == null) {
            System.out.println("ERROR: Could not extract userId from token");
            System.out.println("==========================================\n");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, "Invalid token"));
        }

        var user = userService.findById(userId);
        var problem = problemService.getProblemById(problemId);

        if (user.isEmpty() || problem.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, "User or problem not found"));
        }

        var progressOpt = progressService.getProgress(userId, problemId);
        UserProgress progress;

        if (progressOpt.isPresent()) {
            progress = progressOpt.get();
            progress.setStatus(status);
        } else {
            progress = new UserProgress();
            progress.setUser(user.get());
            progress.setProblem(problem.get());
            progress.setStatus(status);
        }

        UserProgress updated = progressService.updateProgress(progress);
        System.out.println("SUCCESS - Progress updated");
        System.out.println("==========================================\n");

        return ResponseEntity.ok(new ApiResponse(true, "Progress updated", updated));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse> getStats(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        System.out.println("\n========== GET /progress/stats ==========");
        System.out.println("Authorization header: " + authHeader);

        String token = authHeader != null && authHeader.startsWith("Bearer ")
                ? authHeader.substring(7)
                : null;

        Long userId = extractUserIdFromToken(token);

        if (userId == null) {
            System.out.println("ERROR: Could not extract userId from token");
            System.out.println("=========================================\n");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, "Invalid token"));
        }

        long solved = progressService.getSolvedCount(userId);
        long total = problemService.getAllProblems().size();

        Map<String, Long> stats = new HashMap<>();
        stats.put("solved", solved);
        stats.put("total", total);
        stats.put("pending", total - solved);

        System.out.println("SUCCESS - Stats: Solved=" + solved);
        System.out.println("=========================================\n");

        return ResponseEntity.ok(new ApiResponse(true, "Stats fetched", stats));
    }
}