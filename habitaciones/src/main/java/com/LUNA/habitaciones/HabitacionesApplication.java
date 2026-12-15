package com.LUNA.habitaciones;

import com.LUNA.commons.exceptions.GlobalExceptionHandler;
import com.LUNA.commons.configuration.FeingClientConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.LUNA.habitaciones.client")
@Import({FeingClientConfig.class, GlobalExceptionHandler.class})
public class HabitacionesApplication {

	public static void main(String[] args) {
		SpringApplication.run(HabitacionesApplication.class, args);
	}
}
