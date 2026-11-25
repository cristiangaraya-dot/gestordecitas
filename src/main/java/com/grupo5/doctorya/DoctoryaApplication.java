package com.grupo5.doctorya;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(info = @Info(title = "DoctorYa API", version = "1.0", description = "API de agendamiento de citas médicas - Grupo 5, Sprint 1"))
@SpringBootApplication
public class DoctoryaApplication {

	public static void main(String[] args) {
		SpringApplication.run(DoctoryaApplication.class, args);
	}

}
