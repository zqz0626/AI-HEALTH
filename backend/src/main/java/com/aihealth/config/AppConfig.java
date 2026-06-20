package com.aihealth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 应用配置类
 * 读取 application.properties 中的配置
 */
@Configuration
@ConfigurationProperties(prefix = "app")
public class AppConfig {

    private PasswordConfig password;
    private JwtConfig jwt;
    private CaptchaConfig captcha;
    private UserConfig user;
    private DateConfig date;
    private ImageConfig image;

    public static class PasswordConfig {
        private int minLength;
        private String pattern;

        public int getMinLength() {
            return minLength;
        }

        public void setMinLength(int minLength) {
            this.minLength = minLength;
        }

        public String getPattern() {
            return pattern;
        }

        public void setPattern(String pattern) {
            this.pattern = pattern;
        }
    }

    public static class JwtConfig {
        private long expiration;

        public long getExpiration() {
            return expiration;
        }

        public void setExpiration(long expiration) {
            this.expiration = expiration;
        }
    }

    public static class CaptchaConfig {
        private int width;
        private int height;
        private int length;
        private int lines;
        private String chars;

        public int getWidth() {
            return width;
        }

        public void setWidth(int width) {
            this.width = width;
        }

        public int getHeight() {
            return height;
        }

        public void setHeight(int height) {
            this.height = height;
        }

        public int getLength() {
            return length;
        }

        public void setLength(int length) {
            this.length = length;
        }

        public int getLines() {
            return lines;
        }

        public void setLines(int lines) {
            this.lines = lines;
        }

        public String getChars() {
            return chars;
        }

        public void setChars(String chars) {
            this.chars = chars;
        }
    }

    public static class UserConfig {
        private String defaultPassword;
        private String defaultEmailSuffix;

        public String getDefaultPassword() {
            return defaultPassword;
        }

        public void setDefaultPassword(String defaultPassword) {
            this.defaultPassword = defaultPassword;
        }

        public String getDefaultEmailSuffix() {
            return defaultEmailSuffix;
        }

        public void setDefaultEmailSuffix(String defaultEmailSuffix) {
            this.defaultEmailSuffix = defaultEmailSuffix;
        }
    }

    public static class DateConfig {
        private String datetime;
        private String datetimeShort;

        public String getDatetime() {
            return datetime;
        }

        public void setDatetime(String datetime) {
            this.datetime = datetime;
        }

        public String getDatetimeShort() {
            return datetimeShort;
        }

        public void setDatetimeShort(String datetimeShort) {
            this.datetimeShort = datetimeShort;
        }
    }

    public static class ImageConfig {
        private String base64Prefix;

        public String getBase64Prefix() {
            return base64Prefix;
        }

        public void setBase64Prefix(String base64Prefix) {
            this.base64Prefix = base64Prefix;
        }
    }

    public PasswordConfig getPassword() {
        return password;
    }

    public void setPassword(PasswordConfig password) {
        this.password = password;
    }

    public JwtConfig getJwt() {
        return jwt;
    }

    public void setJwt(JwtConfig jwt) {
        this.jwt = jwt;
    }

    public CaptchaConfig getCaptcha() {
        return captcha;
    }

    public void setCaptcha(CaptchaConfig captcha) {
        this.captcha = captcha;
    }

    public UserConfig getUser() {
        return user;
    }

    public void setUser(UserConfig user) {
        this.user = user;
    }

    public DateConfig getDate() {
        return date;
    }

    public void setDate(DateConfig date) {
        this.date = date;
    }

    public ImageConfig getImage() {
        return image;
    }

    public void setImage(ImageConfig image) {
        this.image = image;
    }
}