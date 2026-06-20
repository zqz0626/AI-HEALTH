package com.aihealth.config;

import com.aihealth.util.PhotoConverter;
import com.aihealth.util.ResponseBuilder;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
public class UtilConfig {

    @Bean
    public PhotoConverter photoConverter() {
        return new PhotoConverter();
    }

    @Bean
    public ResponseBuilder responseBuilder(PhotoConverter photoConverter) {
        return new ResponseBuilder(photoConverter);
    }

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(Duration.ofSeconds(30))
                .setReadTimeout(Duration.ofSeconds(120))
                .additionalMessageConverters(new org.springframework.http.converter.json.MappingJackson2HttpMessageConverter())
                .build();
    }
}