package com.blog.management.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.License;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI blogOpenApi(){
        return new OpenAPI()
        .info(new Info()
        .title("Blog Management API")
        .description("REST API for blog posts, comments, authentication and rolse-based access")
        .version("v1")
        .license(new License().name("MIT")));
    }
    
}
