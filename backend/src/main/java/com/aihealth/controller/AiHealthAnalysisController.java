package com.aihealth.controller;

import com.aihealth.entity.HealthAnalysisRecord;
import com.aihealth.service.AiHealthAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/ai-analysis")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AiHealthAnalysisController {

    private static final Logger logger = LoggerFactory.getLogger(AiHealthAnalysisController.class);

    private final AiHealthAnalysisService aiHealthAnalysisService;

    @Autowired
    public AiHealthAnalysisController(AiHealthAnalysisService aiHealthAnalysisService) {
        this.aiHealthAnalysisService = aiHealthAnalysisService;
    }

    /**
     * 生成AI健康分析报告
     */
    @PostMapping("/generate")
    public ResponseEntity<?> generateAnalysis(
            @RequestParam("username") String username,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate) {
        // 参数验证
        if (username == null || username.trim().isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "用户名不能为空");
            return ResponseEntity.badRequest().body(error);
        }
        if (startDate == null || startDate.trim().isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "开始日期不能为空");
            return ResponseEntity.badRequest().body(error);
        }
        if (endDate == null || endDate.trim().isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "结束日期不能为空");
            return ResponseEntity.badRequest().body(error);
        }

        try {
            Map<String, Object> analysis = aiHealthAnalysisService.generateHealthAnalysis(username, startDate, endDate);
            return ResponseEntity.ok(analysis);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "参数错误: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "AI分析失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "服务器内部错误: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * 保存分析记录
     */
    @PostMapping("/save")
    public ResponseEntity<?> saveAnalysis(
            @RequestParam("username") String username,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate,
            @RequestBody Map<String, Object> analysisResult) {
        // 参数验证
        if (username == null || username.trim().isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "用户名不能为空");
            return ResponseEntity.badRequest().body(error);
        }
        if (startDate == null || startDate.trim().isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "开始日期不能为空");
            return ResponseEntity.badRequest().body(error);
        }
        if (endDate == null || endDate.trim().isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "结束日期不能为空");
            return ResponseEntity.badRequest().body(error);
        }
        
        // 验证分析结果数据
        if (analysisResult == null || analysisResult.isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "分析结果数据不能为空");
            return ResponseEntity.badRequest().body(error);
        }
        
        logger.debug("保存分析记录 - 用户名: {}", username);
        logger.debug("保存分析记录 - 开始日期: {}", startDate);
        logger.debug("保存分析记录 - 结束日期: {}", endDate);
        logger.debug("保存分析记录 - 分析结果: {}", analysisResult);

        try {
            aiHealthAnalysisService.saveAnalysisRecord(username, startDate, endDate, analysisResult);
            Map<String, String> success = new HashMap<>();
            success.put("message", "保存成功");
            return ResponseEntity.ok(success);
        } catch (RuntimeException e) {
            logger.error("保存分析记录失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "保存分析失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            logger.error("保存分析记录时发生错误: {}", e.getMessage(), e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "保存分析失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * 获取用户的所有分析记录（包括收藏和未收藏）
     * 与记录模块保持一致，使用 / 路径返回所有记录
     */
    @GetMapping
    public List<HealthAnalysisRecord> getAnalysisRecords(
            @RequestParam("username") String username) {
        try {
            return aiHealthAnalysisService.getAnalysisHistory(username);
        } catch (Exception e) {
            logger.error("获取分析记录失败: {}", e.getMessage(), e);
            return new java.util.ArrayList<>();
        }
    }

    /**
     * 获取收藏的分析记录
     */
    @GetMapping("/favorited")
    public List<HealthAnalysisRecord> getFavoritedRecords(
            @RequestParam("username") String username) {
        try {
            return aiHealthAnalysisService.getFavoritedRecords(username);
        } catch (Exception e) {
            logger.error("获取收藏分析记录失败: {}", e.getMessage(), e);
            return new java.util.ArrayList<>();
        }
    }

    /**
     * 切换收藏状态
     * 与记录模块保持一致，使用 POST 方法
     */
    @PostMapping("/{id}/favorite")
    public HealthAnalysisRecord toggleFavorite(
            @PathVariable("id") Long id,
            @RequestBody FavoriteRequest request) {
        try {
            return aiHealthAnalysisService.toggleFavorite(id, request.isFavorited());
        } catch (Exception e) {
            logger.error("切换收藏状态失败: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 删除单个分析记录
     * 与记录模块保持一致，使用 /{id} 路径
     */
    @DeleteMapping("/{id}")
    public void deleteRecord(
            @PathVariable("id") Long id) {
        aiHealthAnalysisService.deleteRecord(id);
    }

    /**
     * 批量删除分析记录
     * 与记录模块保持一致
     */
    @DeleteMapping("/batch-delete")
    public void batchDeleteRecords(
            @RequestBody List<Long> ids) {
        aiHealthAnalysisService.batchDeleteRecords(ids);
    }

    /**
     * 删除未收藏的记录
     */
    @DeleteMapping("/unfavorited")
    public void deleteUnfavoritedRecords(
            @RequestParam("username") String username) {
        aiHealthAnalysisService.deleteUnfavoritedRecords(username);
    }

    /**
     * 更新分析记录
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRecord(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> record) {
        try {
            HealthAnalysisRecord updatedRecord = aiHealthAnalysisService.updateRecord(id, record);
            return ResponseEntity.ok(updatedRecord);
        } catch (Exception e) {
            logger.error("更新分析记录失败: {}", e.getMessage(), e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "更新分析记录失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // 请求体类
    public static class FavoriteRequest {
        private boolean favorited;

        public boolean isFavorited() {
            return favorited;
        }

        public void setFavorited(boolean favorited) {
            this.favorited = favorited;
        }
    }
}
