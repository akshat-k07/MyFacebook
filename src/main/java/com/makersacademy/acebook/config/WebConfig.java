package com.makersacademy.acebook.config;

import com.makersacademy.acebook.interceptors.BannedUserInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final BannedUserInterceptor bannedUserInterceptor;

    @Autowired
    public WebConfig(BannedUserInterceptor bannedUserInterceptor) {
        this.bannedUserInterceptor = bannedUserInterceptor;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**").addResourceLocations("file:uploads/");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // This line tells Spring to automatically apply MyCustomInterceptor
        // to every incoming request matching the specified path patterns.
        registry.addInterceptor(bannedUserInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/",
                        "/users/after-login",
                        "/users/banned",
                        "/error/404",
                        "/error",
                        "/css/**",
                        "/logout"
                );
    }
}
