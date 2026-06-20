/**
 * AI-HEALTH 应用主类
 * 项目的入口点，负责启动 Spring Boot 应用
 */
package com.aihealth;

import com.aihealth.config.UtilConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.lang.NonNull;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.aihealth"})
@EnableJpaRepositories(basePackages = {"com.aihealth.repository"})
@EntityScan(basePackages = {"com.aihealth.entity"})
@EnableCaching
@EnableAsync
@EnableScheduling
@Import(UtilConfig.class)
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
    
    /**
     * Web 配置类
     * 负责配置静态资源访问路径，用于访问上传的文件
     */
    @Configuration
    public static class WebConfig implements WebMvcConfigurer {
        /**
         * 配置静态资源访问路径
         * @param registry 资源处理器注册表
         */
        @Override
        public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
            // 配置静态资源访问路径
            String uploadDir = System.getProperty("user.dir") + "/uploads/";
            registry.addResourceHandler("/uploads/**")
                    .addResourceLocations("file:" + uploadDir);
        }
    }
}