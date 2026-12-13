package com.imagetool.config;

import com.imagetool.image.ops.OperationRegistry;
import com.imagetool.image.ops.Operations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OperationConfig {

    @Bean
    public OperationRegistry operationRegistry() {
        return new OperationRegistry(Operations.all());
    }
}
