/**
 * 验证码控制器
 * 负责生成验证码图片并返回给前端
 */
package com.aihealth.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import com.aihealth.config.AppConfig;
import javax.imageio.ImageIO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/v1")
public class CaptchaController {

    /** Token-based captcha store: token -> captcha text (lowercase) */
    private static final ConcurrentHashMap<String, String> CAPTCHA_STORE = new ConcurrentHashMap<>();

    /**
     * Validate captcha using the token-based approach.
     * Returns true if the captcha matches, and removes the token from the store.
     */
    public static boolean validateCaptchaByToken(String token, String userInput) {
        if (token == null || token.isEmpty() || userInput == null || userInput.isEmpty()) {
            return false;
        }
        String storedCaptcha = CAPTCHA_STORE.remove(token);
        if (storedCaptcha == null) {
            return false;
        }
        return userInput.toLowerCase().equals(storedCaptcha);
    }

    private final AppConfig appConfig;
    
    @Autowired
    public CaptchaController(AppConfig appConfig) {
        this.appConfig = appConfig;
    }
    
    private int getWidth() {
        return appConfig.getCaptcha().getWidth();
    }
    
    private int getHeight() {
        return appConfig.getCaptcha().getHeight();
    }
    
    private int getCodeLength() {
        return appConfig.getCaptcha().getLength();
    }
    
    private int getInterferenceLines() {
        return appConfig.getCaptcha().getLines();
    }
    
    private String getCharacters() {
        return appConfig.getCaptcha().getChars();
    }

    /**
     * 生成验证码图片
     * @param request HTTP请求对象，用于获取会话
     * @return 包含验证码图片Base64字符串和token的响应对象
     * @throws IOException 图片生成过程中可能出现的IO异常
     */
    @Operation(summary = "生成验证码图片", description = "返回验证码图片，同时将验证码存储到会话中")
    @ApiResponse(responseCode = "200", description = "成功生成验证码图片", content = @Content(mediaType = "application/json"))
    @GetMapping("/captcha")
    public Map<String, Object> generateCaptcha(HttpServletRequest request) throws IOException {
        // 创建图片缓冲区
        BufferedImage image = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        // 设置背景色
        g.setColor(new Color(240, 240, 240));
        g.fillRect(0, 0, getWidth(), getHeight());

        // 生成随机验证码
        Random random = new Random();
        StringBuilder code = new StringBuilder();

        // 绘制验证码
        g.setFont(new Font("Arial", Font.BOLD, 20));
        for (int i = 0; i < getCodeLength(); i++) {
            char c = getCharacters().charAt(random.nextInt(getCharacters().length()));
            code.append(c);
            // 随机颜色
            g.setColor(new Color(random.nextInt(255), random.nextInt(255), random.nextInt(255)));
            // 随机位置和角度
            int x = 20 + i * 20;
            int y = 25 + random.nextInt(10);
            double theta = random.nextDouble() * Math.PI / 4 - Math.PI / 8;
            g.rotate(theta, x, y);
            g.drawString(String.valueOf(c), x, y);
            g.rotate(-theta, x, y);
        }

        // 绘制干扰线
        for (int i = 0; i < getInterferenceLines(); i++) {
            g.setColor(new Color(random.nextInt(255), random.nextInt(255), random.nextInt(255)));
            g.drawLine(random.nextInt(getWidth()), random.nextInt(getHeight()), random.nextInt(getWidth()), random.nextInt(getHeight()));
        }

        // 关闭图形上下文
        g.dispose();

        // 将验证码存储到会话中
        HttpSession session = request.getSession();
        session.setAttribute("captcha", code.toString().toLowerCase());

        // 将图片转换为Base64字符串
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        ImageIO.write(image, "jpeg", baos);
        byte[] imageBytes = baos.toByteArray();
        String base64Image = Base64.getEncoder().encodeToString(imageBytes);
        String captchaImage = "data:image/jpeg;base64," + base64Image;

        // 生成验证码token (使用简单的随机字符串)
        String token = Long.toString(System.currentTimeMillis()) + "-" + random.nextInt(1000);

        // 将验证码文本存储到 token 映射中 (用于后续校验)
        CAPTCHA_STORE.put(token, code.toString().toLowerCase());

        // 限制存储大小，防止内存泄漏（超过1000条时清空旧数据）
        if (CAPTCHA_STORE.size() > 1000) {
            CAPTCHA_STORE.clear();
        }

        // 构建响应
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "获取验证码成功");
        
        Map<String, String> data = new HashMap<>();
        data.put("captcha", captchaImage);
        data.put("token", token);
        
        response.put("data", data);
        response.put("error", null);

        return response;
    }

    /**
     * 调试接口：获取当前会话中的验证码文本（仅开发环境使用）
     */
    @GetMapping("/captcha-text")
    public Map<String, Object> getCaptchaText(HttpServletRequest request) {
        HttpSession session = request.getSession();
        String captchaText = (String) session.getAttribute("captcha");
        Map<String, Object> result = new HashMap<>();
        result.put("captcha", captchaText != null ? captchaText : "null");
        return result;
    }
}