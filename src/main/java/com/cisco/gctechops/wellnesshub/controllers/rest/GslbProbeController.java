package com.cisco.gctechops.wellnesshub.controllers.rest;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

@Controller
@RateLimiter(name = "RestApiLimiter")
public class GslbProbeController {
    @GetMapping("/gslb-probe")
    @ResponseStatus(HttpStatus.OK)
    public void gslbProbe() {

    }
}
