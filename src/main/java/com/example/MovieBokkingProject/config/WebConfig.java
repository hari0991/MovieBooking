package com.example.MovieBokkingProject.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/movie-images/**")
                .addResourceLocations("file:/C:/Users/basha/Desktop/movie-images/"); // Axxxdjust path for your OS
    }
}
