package com.example.SupportDesk.report;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.SupportDesk.report.dto.MonthlyReportResponse;
@RestController 
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService){
        this.reportService = reportService;
    }

    @GetMapping("/monthly")
    public MonthlyReportResponse monthly(@RequestParam("clientId") Long clientId, @RequestParam("month") String month) {
        return reportService.monthly(clientId, month);
    }
}
