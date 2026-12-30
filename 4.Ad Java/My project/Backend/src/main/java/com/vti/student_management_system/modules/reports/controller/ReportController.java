package com.vti.student_management_system.modules.reports.controller;

import com.vti.student_management_system.modules.reports.dto.ReportDtos.ReportSummaryResponse;
import com.vti.student_management_system.modules.reports.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/summary")
    public ReportSummaryResponse getSummary(
            @RequestParam(required = false) String semester,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Integer classId) {
        return reportService.getSummary(semester, department, classId);
    }

    @GetMapping("/export/csv")
    public ResponseEntity<byte[]> exportCsv(
            @RequestParam(required = false) String semester,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Integer classId) {
        byte[] data = reportService.exportCsv(semester, department, classId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"bao-cao-hoc-luc.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(data);
    }
}
