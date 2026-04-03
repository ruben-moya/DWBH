package com.cisco.gctechops.wellnesshub.cors;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
public class RequestBasedCorsConfigurationSource implements CorsConfigurationSource {

  @Override
  public CorsConfiguration getCorsConfiguration(HttpServletRequest request) {
    log.info("{}: {}", request.getMethod(), request.getRequestURI());
    if (!request.getRequestURI().matches("^/(api|api-auth)/.*")) {
      return null;
  }
    
    CorsConfiguration corsConfiguration = new CorsConfiguration();
    String[] methods = {"GET", "POST", "OPTIONS", "PUT", "PATCH", "DELETE"};
    String[] headers = {"Authorization", "Access-Control-Allow-Credentials", "content-type"};

    String origin = request.getHeader("origin");
    log.info("origin: {}", origin);
    corsConfiguration.setAllowedOrigins(Collections.singletonList(origin));

    corsConfiguration.setAllowedMethods(Arrays.asList(methods));
    corsConfiguration.setAllowedHeaders(Arrays.asList(headers));
    corsConfiguration.addExposedHeader("Authorization");
    corsConfiguration.setAllowCredentials(true);
    
    return corsConfiguration;
  }

}
