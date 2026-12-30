package com.vti.student_management_system.modules.scores.controller;

import com.vti.student_management_system.common.security.CustomUserDetails;
import com.vti.student_management_system.modules.scores.dto.ScoreDtos.*;
import com.vti.student_management_system.modules.scores.service.ScoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/scores")
@RequiredArgsConstructor
public class ScoreController {

    private final ScoreService scoreService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public List<ScoreSheetRow> getScoreSheet(
            @RequestParam String semester,
            @RequestParam Integer courseId,
            @RequestParam Integer classId) {
        return scoreService.getScoreSheet(semester, courseId, classId);
    }

    @PostMapping("/batch")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public List<ScoreSheetRow> saveBatch(@Valid @RequestBody BatchSaveScoresRequest request) {
        return scoreService.saveBatch(request);
    }

    @GetMapping("/semesters")
    public List<String> getSemesters() {
        return scoreService.getSemesters();
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public StudentTranscriptResponse getMyTranscript(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam(required = false) String semester) {
        return scoreService.getMyTranscript(currentUser.getAccountId(), semester);
    }
}
