package com.tassisfernando.chamegoapi;

import com.tassisfernando.chamegoapi.infrastructure.config.ChamegoDigestNotificacaoProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication(scanBasePackages = "com.tassisfernando.chamegoapi")
@EnableConfigurationProperties(ChamegoDigestNotificacaoProperties.class)
public class ChamegoApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChamegoApiApplication.class, args);
    }
}
