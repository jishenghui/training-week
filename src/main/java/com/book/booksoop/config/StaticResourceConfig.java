package com.book.booksoop.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源访问路径
        registry.addResourceHandler("/src/main/resources/static/images/**")
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/src/main/resources/static/images/");
        
        // 添加额外的映射路径以便于访问
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/src/main/resources/static/images/");
        
        // 为前端直接访问资源添加映射
        registry.addResourceHandler("/static/images/**")
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/src/main/resources/static/images/");
    }
}