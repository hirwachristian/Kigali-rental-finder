package com.christian.kigali.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${file.upload-dir:uploads/}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = uploadDir;
        if (!location.endsWith("/")) {
            location = location + "/";
        }
        // Map /uploads/** to the filesystem directory defined by file.upload-dir
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + location);
    }
}
