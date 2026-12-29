package com.asindu.jinadasa_pos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@ConfigurationPropertiesScan
@SpringBootApplication
public class JinadasaPosApplication {

	public static void main(String[] args) {
		SpringApplication.run(JinadasaPosApplication.class, args);
	}

}
