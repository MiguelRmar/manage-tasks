package com.example.demo.config;

import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import com.example.demo.controller.TaskController;
import com.example.demo.controller.AuthController;
import com.example.demo.exception.GlobalExceptionMapper;
import com.example.demo.exception.ValidationExceptionMapper;
import io.swagger.v3.jaxrs2.integration.resources.OpenApiResource;

@Configuration
public class JerseyConfig extends ResourceConfig {

    public JerseyConfig() {
    }

    @PostConstruct
    public void init() {
        register(TaskController.class);
        register(AuthController.class);
        register(GlobalExceptionMapper.class);
        register(ValidationExceptionMapper.class);
        register(OpenApiResource.class);
    }
}
