package com.cisco.gctechops.wellnesshub.config;

import com.cisco.gctechops.wellnesshub.filters.IPBlockFilter;
import com.cisco.gctechops.wellnesshub.filters.MvcViewExceptionHandlingFilter;
import com.cisco.gctechops.wellnesshub.filters.RateLimitingFilter;
import com.cisco.gctechops.wellnesshub.filters.RestApiExceptionHandlingFilter;
import com.cisco.gctechops.wellnesshub.services.AllowedIPService;
import com.cisco.gctechops.wellnesshub.services.BlockedIPService;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration
public class FilterConfig {
    @Autowired
    RateLimiterRegistry rateLimiterRegistry;
    @Autowired
    BlockedIPService blockedIPService;
    @Autowired
    AllowedIPService allowedIPService;


    @Bean
    public FilterRegistrationBean<IPBlockFilter> ipBlockFilter() {
        FilterRegistrationBean<IPBlockFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new IPBlockFilter(blockedIPService));
        registrationBean.addUrlPatterns("/*");
        registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registrationBean;
    }

    @Bean
    public FilterRegistrationBean<RateLimitingFilter> restApiRateLimitingFilter() {
        FilterRegistrationBean<RateLimitingFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new RateLimitingFilter(rateLimiterRegistry,
                                                          allowedIPService,
                                                          "RestApiLimiter"));
        registrationBean.addUrlPatterns("/api/*");
        registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE + 1);
        return registrationBean;
    }


    @Bean
    public FilterRegistrationBean<RestApiExceptionHandlingFilter> restApiExceptionHandlingFilter() {
        FilterRegistrationBean<RestApiExceptionHandlingFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new RestApiExceptionHandlingFilter());
        registrationBean.addUrlPatterns("/api/*");
        registrationBean.setOrder(Ordered.LOWEST_PRECEDENCE - 1);
        return registrationBean;
    }

    @Bean
    public FilterRegistrationBean<RateLimitingFilter> mvcViewRateLimitingFilter() {
        FilterRegistrationBean<RateLimitingFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new RateLimitingFilter(rateLimiterRegistry,
                                                          allowedIPService,
                                                          "MvcViewLimiter"));
        registrationBean.addUrlPatterns("/*");
        registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE + 2);
        return registrationBean;
    }

    @Bean
    public FilterRegistrationBean<MvcViewExceptionHandlingFilter> mvcViewExceptionHandlingFilter() {
        FilterRegistrationBean<MvcViewExceptionHandlingFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new MvcViewExceptionHandlingFilter());
        registrationBean.addUrlPatterns("/*");
        registrationBean.setOrder(Ordered.LOWEST_PRECEDENCE);
        return registrationBean;
    }


}