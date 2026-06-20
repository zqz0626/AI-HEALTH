package com.aihealth.service.impl;

import com.aihealth.service.AiHealthAnalysisService;
import com.aihealth.service.ReportHtmlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ReportHtmlServiceImpl implements ReportHtmlService {

    private static final Logger logger = LoggerFactory.getLogger(ReportHtmlServiceImpl.class);

    @Autowired
    private AiHealthAnalysisService aiHealthAnalysisService;

    @Override
    public String generateHtmlReport(String username, String startDate, String endDate, String reportType) {
        logger.info("生成HTML报告 - 用户: {}, 类型: {}, 周期: {} ~ {}", username, reportType, startDate, endDate);

        // 调用AI健康分析服务获取分析内容
        Map<String, Object> result = aiHealthAnalysisService.generateHealthAnalysis(username, startDate, endDate);
        String analysisContent = (String) result.get("analysis");

        // 将Markdown转换为HTML
        String htmlContent = convertMarkdownToHtml(analysisContent);

        // 构建完整的HTML页面
        return buildHtmlPage(username, startDate, endDate, reportType, htmlContent);
    }

    private String convertMarkdownToHtml(String markdown) {
        if (markdown == null || markdown.trim().isEmpty()) {
            return "<p>暂无分析内容</p>";
        }

        String html = markdown;

        // 转换加粗 **text** -> <strong>text</strong>
        html = html.replaceAll("\\*\\*(.+?)\\*\\*", "<strong>$1</strong>");

        // 转换标题 # -> <h1>, ## -> <h2>, ### -> <h3>, #### -> <h4>
        html = html.replaceAll("(?m)^#### (.+)$", "<h4>$1</h4>");
        html = html.replaceAll("(?m)^### (.+)$", "<h3>$1</h3>");
        html = html.replaceAll("(?m)^## (.+)$", "<h2>$1</h2>");
        html = html.replaceAll("(?m)^# (.+)$", "<h1>$1</h1>");

        // 转换无序列表 - item -> <li>item</li>，群组用 <ul> 包裹
        html = convertListItems(html);

        // 转换换行符 -> <br>，但先保留空行用于分段
        // 按双换行分段，每个段落用 <p> 包裹
        StringBuilder sb = new StringBuilder();
        String[] paragraphs = html.split("\n\n");
        for (String para : paragraphs) {
            String trimmed = para.trim();
            if (trimmed.isEmpty()) continue;
            // 跳过已经是HTML标签的块
            if (trimmed.startsWith("<h") || trimmed.startsWith("<ul") || trimmed.startsWith("<hr")) {
                sb.append(trimmed).append("\n");
            } else {
                // 替换单换行为<br/>
                String inner = trimmed.replace("\n", "<br/>");
                sb.append("<p>").append(inner).append("</p>\n");
            }
        }

        // 转换分隔线 --- -> <hr/>
        String result = sb.toString().replaceAll("^---+$", "<hr/>");

        return result;
    }

    private String convertListItems(String html) {
        // 匹配连续的 - 开头行，用 <ul> 包裹
        Pattern listPattern = Pattern.compile("((?:^- .+$\n?)+)", Pattern.MULTILINE);
        Matcher matcher = listPattern.matcher(html);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String listBlock = matcher.group(1);
            String[] items = listBlock.trim().split("\n");
            StringBuilder listHtml = new StringBuilder("<ul>\n");
            for (String item : items) {
                String trimmed = item.trim();
                if (trimmed.startsWith("- ")) {
                    listHtml.append("  <li>").append(trimmed.substring(2)).append("</li>\n");
                }
            }
            listHtml.append("</ul>");
            matcher.appendReplacement(sb, Matcher.quoteReplacement(listHtml.toString()));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private String buildHtmlPage(String username, String startDate, String endDate, String reportType, String htmlContent) {
        String title = "AI健康" + reportType;

        return "<!DOCTYPE html>\n" +
                "<html lang=\"zh-CN\">\n" +
                "<head>\n" +
                "  <meta charset=\"UTF-8\">\n" +
                "  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n" +
                "  <title>" + title + "</title>\n" +
                "  <style>\n" +
                "    * { margin: 0; padding: 0; box-sizing: border-box; }\n" +
                "    body {\n" +
                "      font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;\n" +
                "      background: linear-gradient(135deg, #e8f4fd 0%, #f0f5ff 100%);\n" +
                "      min-height: 100vh;\n" +
                "      padding: 20px;\n" +
                "      color: #333;\n" +
                "    }\n" +
                "    .container {\n" +
                "      max-width: 800px;\n" +
                "      margin: 0 auto;\n" +
                "      background: #ffffff;\n" +
                "      border-radius: 16px;\n" +
                "      box-shadow: 0 4px 24px rgba(0, 0, 0, 0.08);\n" +
                "      overflow: hidden;\n" +
                "    }\n" +
                "    .header {\n" +
                "      background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);\n" +
                "      color: #ffffff;\n" +
                "      padding: 32px 40px;\n" +
                "      text-align: center;\n" +
                "    }\n" +
                "    .header h1 {\n" +
                "      font-size: 28px;\n" +
                "      font-weight: 600;\n" +
                "      margin-bottom: 8px;\n" +
                "    }\n" +
                "    .header .period {\n" +
                "      font-size: 14px;\n" +
                "      opacity: 0.85;\n" +
                "    }\n" +
                "    .content {\n" +
                "      padding: 32px 40px;\n" +
                "      line-height: 1.8;\n" +
                "    }\n" +
                "    .content h1 {\n" +
                "      font-size: 24px;\n" +
                "      color: #1e40af;\n" +
                "      margin: 24px 0 12px;\n" +
                "      padding-bottom: 8px;\n" +
                "      border-bottom: 2px solid #e0e7ff;\n" +
                "    }\n" +
                "    .content h2 {\n" +
                "      font-size: 20px;\n" +
                "      color: #2563eb;\n" +
                "      margin: 20px 0 10px;\n" +
                "    }\n" +
                "    .content h3 {\n" +
                "      font-size: 17px;\n" +
                "      color: #3b82f6;\n" +
                "      margin: 16px 0 8px;\n" +
                "    }\n" +
                "    .content h4 {\n" +
                "      font-size: 15px;\n" +
                "      color: #4b5563;\n" +
                "      margin: 12px 0 6px;\n" +
                "    }\n" +
                "    .content p {\n" +
                "      margin: 10px 0;\n" +
                "      color: #4b5563;\n" +
                "    }\n" +
                "    .content ul {\n" +
                "      margin: 10px 0;\n" +
                "      padding-left: 24px;\n" +
                "    }\n" +
                "    .content li {\n" +
                "      margin: 6px 0;\n" +
                "      color: #4b5563;\n" +
                "    }\n" +
                "    .content strong {\n" +
                "      color: #1e40af;\n" +
                "    }\n" +
                "    .content hr {\n" +
                "      border: none;\n" +
                "      border-top: 1px solid #e0e7ff;\n" +
                "      margin: 20px 0;\n" +
                "    }\n" +
                "    .footer {\n" +
                "      background: #f8fafc;\n" +
                "      border-top: 1px solid #e2e8f0;\n" +
                "      padding: 24px 40px;\n" +
                "      text-align: center;\n" +
                "    }\n" +
                "    .footer .disclaimer {\n" +
                "      font-size: 12px;\n" +
                "      color: #94a3b8;\n" +
                "      line-height: 1.6;\n" +
                "    }\n" +
                "    .footer .brand {\n" +
                "      margin-top: 8px;\n" +
                "      font-size: 13px;\n" +
                "      color: #64748b;\n" +
                "    }\n" +
                "  </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "  <div class=\"container\">\n" +
                "    <div class=\"header\">\n" +
                "      <h1>" + title + "</h1>\n" +
                "      <div class=\"period\">分析周期：" + formatDate(startDate) + " ~ " + formatDate(endDate) + " | 用户：" + username + "</div>\n" +
                "    </div>\n" +
                "    <div class=\"content\">\n" +
                htmlContent + "\n" +
                "    </div>\n" +
                "    <div class=\"footer\">\n" +
                "      <div class=\"disclaimer\">\n" +
                "        <strong>免责声明：</strong>本报告仅基于用户提供的健康数据生成AI分析结果，不构成医疗建议。如有健康疑虑，请咨询专业医生获取专业的医疗建议。\n" +
                "      </div>\n" +
                "      <div class=\"brand\">AI Health · 智能健康管理平台</div>\n" +
                "    </div>\n" +
                "  </div>\n" +
                "</body>\n" +
                "</html>";
    }

    private String formatDate(String dateStr) {
        if (dateStr == null || dateStr.length() < 10) {
            return dateStr;
        }
        return dateStr.substring(0, 10);
    }
}
