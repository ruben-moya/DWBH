package com.cisco.gctechops.wellnesshub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableAspectJAutoProxy
@EnableCaching
public class WellnessHubApplication {

	public static void main(String[] args) {
		SpringApplication.run(WellnessHubApplication.class, args);
	}

}
