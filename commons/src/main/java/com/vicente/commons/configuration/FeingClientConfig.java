package com.vicente.commons.configuration;

import com.vicente.commons.clients.FeignErrorDecoder;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeingClientConfig {

    @Bean
    ErrorDecoder errorDecoder(){
        return new FeignErrorDecoder();

    }
}
