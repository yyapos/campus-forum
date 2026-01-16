//package com.shenkong.filter;
//
//import jakarta.servlet.*;
//import jakarta.servlet.annotation.WebFilter;
//import org.springframework.stereotype.Component;
//
//import java.io.IOException;
//
///**
// * @Author 写你的名字
// * @Date 2026/1/13 上午11:40 （可以根据需要修改）
// * @Version 1.0 （版本号）
// */
//@WebFilter("/*")
//@Component
//public class GlobalFilter implements Filter {
//
//    @Override
//    public void init(FilterConfig filterConfig) throws ServletException {
//        Filter.super.init(filterConfig);
//    }
//
//    @Override
//    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
//        System.out.println("11111111");
//        servletResponse.setContentType("application/json;charset=utf-8");
////        servletResponse.setCharacterEncoding("utf-8");
//        filterChain.doFilter(servletRequest,servletResponse);
//    }
//
//    @Override
//    public void destroy() {
//        Filter.super.destroy();
//    }
//}
