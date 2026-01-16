package com.shenkong.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 虚拟路径映射配置：图片访问
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 虚拟路径 /images/partners/** 映射到本地路径 D:\images\campus
        registry.addResourceHandler("/images/partners/**")
                .addResourceLocations("file:D:/images/campus");
    }

}