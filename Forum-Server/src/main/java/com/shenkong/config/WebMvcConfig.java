package com.shenkong.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.nio.file.Paths;

/**
 * 虚拟路径映射配置：图片访问
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    // 读取配置文件中的 基础路径 和 子目录（与 FileUploadUtil 一致）
    @Value("${file.upload.base-path:${user.dir}}")
    private String basePath;

    @Value("${file.upload.sub-dir:images/campus}")
    private String subDir;

    // 读取前端访问的虚拟路径前缀（对应你原有 /images/partners/**）
    @Value("${file.upload.access-path:/images/partners}")
    private String accessPath;

//    @Override
//    public void addResourceHandlers(ResourceHandlerRegistry registry) {
//        // 虚拟路径 /images/partners/** 映射到本地路径 D:\images\campus
//        registry.addResourceHandler("/images/partners/**")
//                .addResourceLocations("file:D:/images/campus");
//    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 1. 拼接本地真实路径（兼容 Windows/Linux）
        // 格式必须是 "file:" + 绝对路径 + "/"（结尾的 "/" 不能少，否则映射会出错）
        String localDir = Paths.get(basePath,subDir).toFile().getAbsolutePath();
//        String localPath = "file:" + Paths.get(basePath, subDir).toFile().getAbsolutePath() ;
        String localPath  = "file:" +localDir + File.separator;
        // 2. 虚拟路径规则：accessPath + "/**"（对应你原有 /images/partners/**）
        String resourcePattern = accessPath + "**";
        String classpathPath = "classpath:/static/images/partners/";
        // 3. 注册映射：虚拟路径 → 本地路径
        registry.addResourceHandler(resourcePattern)
                .addResourceLocations(localPath)
                        .addResourceLocations(classpathPath);
    // 静态资源缓存1小时（可选，优化性能）


        // 打印映射信息（方便调试）
        System.out.printf("静态资源映射成功：%s → %s%n", resourcePattern, localPath);
        System.out.printf("项目内路径：%s%n", classpathPath);
    }
}