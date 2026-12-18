package com.LUNA.commons.configuration;

import com.LUNA.commons.clients.FeignErrorDecoder;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Import(FeignAuthForwardingConfig.class)
public class FeingClientConfig {

    @Bean
    ErrorDecoder errorDecoder(){
        return new FeignErrorDecoder();

    }
}
