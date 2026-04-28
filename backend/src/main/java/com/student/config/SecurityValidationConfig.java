package com.student.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("prod")
public class SecurityValidationConfig implements CommandLineRunner {

    @Value("${DB_PASSWORD:}")
    private String dbPassword;

    @Value("${JWT_SECRET:}")
    private String jwtSecret;

    @Override
    public void run(String... args) {
        log.info("=========================================");
        log.info("    生产环境安全配置校验中...");
        log.info("=========================================");

        boolean hasError = false;
        StringBuilder errors = new StringBuilder();

        if (dbPassword == null || dbPassword.trim().isEmpty()) {
            errors.append("\n  - 数据库密码未配置 (DB_PASSWORD)");
            hasError = true;
        } else if ("root".equals(dbPassword.trim())) {
            log.warn("警告：生产环境不建议使用默认密码 'root'");
        }

        if (jwtSecret == null || jwtSecret.trim().isEmpty()) {
            errors.append("\n  - JWT密钥未配置 (JWT_SECRET)");
            hasError = true;
        } else if (jwtSecret.length() < 32) {
            log.warn("警告：JWT密钥长度不足，建议至少32个字符");
        }

        if (hasError) {
            log.error("=========================================");
            log.error("    生产环境配置不完整！");
            log.error("缺失的配置项：{}", errors);
            log.error("=========================================");
            throw new IllegalStateException("生产环境敏感配置未设置：" + errors);
        }

        log.info("生产环境安全配置校验通过！");
        log.info("=========================================");
    }
}
