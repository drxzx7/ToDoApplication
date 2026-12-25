package com.data.todoApp.Config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@Configuration
@OpenAPIDefinition(
		info = @Info(
				title = "ToDoApp Daily Task Management API",
				version = "1.0.0",
				description = "Spring Boot REST API to assign, retrieve, update, search, track, and delete daily tasks."))
public class OpenApiConfig {
}
