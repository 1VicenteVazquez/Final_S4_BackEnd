package com.LUNA.reserva;

import com.LUNA.commons.configuration.FeingClientConfig;
import com.LUNA.commons.exceptions.GlobalExceptionHandler;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.LUNA.reserva.client")
@Import({FeingClientConfig.class, GlobalExceptionHandler.class})
public class ReservaApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReservaApplication.class, args);


	}

}
