package com.hoainhi.staywise;

import io.jsonwebtoken.Jwts;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.Base64;

@SpringBootApplication
@EnableScheduling
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
public class StaywiseApplication {

	public static void main(String[] args) {
		SpringApplication.run(StaywiseApplication.class, args);
		String secret = Base64.getEncoder()
				.encodeToString(
						Jwts.SIG.HS256.key()
								.build()
								.getEncoded()
				);

		System.out.println(secret);
	}

}
