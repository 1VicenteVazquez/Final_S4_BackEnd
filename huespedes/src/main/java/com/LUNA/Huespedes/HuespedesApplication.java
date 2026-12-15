package com.LUNA.Huespedes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Import;
import com.LUNA.commons.configuration.FeingClientConfig;
import com.LUNA.commons.exceptions.GlobalExceptionHandler;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.LUNA.commons.clients")
@Import({FeingClientConfig.class, GlobalExceptionHandler.class})
public class HuespedesApplication {

	public static void main(String[] args) {
		SpringApplication.run(HuespedesApplication.class, args);
	}

}
