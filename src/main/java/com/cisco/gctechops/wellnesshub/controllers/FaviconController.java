package com.cisco.gctechops.wellnesshub.controllers;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.view.RedirectView;

@Controller
@RateLimiter(name = "backendMvc")
public class FaviconController {

    @GetMapping("/favicon.ico")
    public RedirectView redirectFavicon() {
        return new RedirectView("/favicon.png");
    }
}
