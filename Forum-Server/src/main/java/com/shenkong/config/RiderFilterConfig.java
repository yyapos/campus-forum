//package com.shenkong.config;
//
//import com.shenkong.filter.RiderTokenFilter;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.web.servlet.FilterRegistrationBean;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
///**
// * 过滤器注册配置
// */
//@Configuration
//public class RiderFilterConfig {
//
//    @Autowired
//    private RiderTokenFilter riderTokenFilter;
//
//    @Bean
//    public FilterRegistrationBean<RiderTokenFilter> riderTokenFilterRegistration() {
//        FilterRegistrationBean<RiderTokenFilter> registrationBean = new FilterRegistrationBean<>();
//        registrationBean.setFilter(riderTokenFilter);
//        // 仅拦截骑手端接口（精准匹配，不影响其他端）
//        registrationBean.addUrlPatterns("/riderUser/*");
//        // 过滤器名称
//        registrationBean.setName("riderTokenFilter");
//        // 执行顺序（数字越小越先执行）
//        registrationBean.setOrder(1);
//        return registrationBean;
//    }
//}