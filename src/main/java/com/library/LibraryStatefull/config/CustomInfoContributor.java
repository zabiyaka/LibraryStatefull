package com.library.LibraryStatefull.config;

import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.boot.info.BuildProperties;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class CustomInfoContributor implements InfoContributor {

    private final BuildProperties buildProperties;
    private final Environment environment;

    public CustomInfoContributor(Environment environment) {
        this.environment = environment;
        this.buildProperties = null; // Spring Boot создаст автоматически если есть build-info
    }

    @Override
    public void contribute(Info.Builder builder) {
        Map<String, Object> details = new HashMap<>();

        // Информация о приложении
        details.put("name", "Library Stateful Service");
        details.put("description", "Stateful сервис бронирования книг");
        details.put("version", "1.0.0");
        details.put("email", "support@library.com");
        details.put("url", "The site is under development");
        details.put("stage", "development");
        details.put("author", "Kryuchkov Nikolay");

        // Версия Spring Boot
        String springBootVersion = org.springframework.boot.SpringBootVersion.getVersion();
        details.put("springBootVersion", springBootVersion);

        // Java информация
        Map<String, String> javaInfo = new HashMap<>();
        javaInfo.put("version", System.getProperty("java.version"));
        javaInfo.put("vendor", System.getProperty("java.vendor"));
        javaInfo.put("runtime", System.getProperty("java.runtime.name"));
        details.put("java", javaInfo);

        // Системная информация
        Map<String, String> systemInfo = new HashMap<>();
        systemInfo.put("os", System.getProperty("os.name"));
        systemInfo.put("arch", System.getProperty("os.arch"));
        systemInfo.put("timezone", System.getProperty("user.timezone"));
        details.put("system", systemInfo);

        // Добавляем все
        builder.withDetails(details);
    }
}