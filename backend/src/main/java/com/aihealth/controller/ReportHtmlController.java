package com.aihealth.controller;

import com.aihealth.service.ReportHtmlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/v1/report-html")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ReportHtmlController {

    private static final Logger logger = LoggerFactory.getLogger(ReportHtmlController.class);

    private final ReportHtmlService reportHtmlService;

    @Autowired
    public ReportHtmlController(ReportHtmlService reportHtmlService) {
        this.reportHtmlService = reportHtmlService;
    }

    @GetMapping("/generate")
    public ResponseEntity<String> generateHtmlReport(
            @RequestParam("username") String username,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate,
            @RequestParam(value = "type", defaultValue = "weekly") String type) {

        logger.info("生成HTML报告 - 用户: {}, 类型: {}, 周期: {} ~ {}", username, type, startDate, endDate);

        try {
            String html = reportHtmlService.generateHtmlReport(username, startDate, endDate, type);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                    .body(html);
        } catch (Exception e) {
            logger.error("生成HTML报告失败: {}", e.getMessage(), e);
            String errorHtml = "<html><body><h1>报告生成失败</h1><p>" + e.getMessage() + "</p></body></html>";
            return ResponseEntity.internalServerError()
                    .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                    .body(errorHtml);
        }
    }
}
