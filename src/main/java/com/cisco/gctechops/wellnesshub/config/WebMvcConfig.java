package com.cisco.gctechops.wellnesshub.config;

import com.cisco.gctechops.wellnesshub.converters.StringToLocalDateConverter;
import com.cisco.gctechops.wellnesshub.cors.RequestBasedCorsConfigurationSource;
import com.cisco.gctechops.wellnesshub.interceptors.BuildVersionHeaderInterceptor;
import com.cisco.gctechops.wellnesshub.interceptors.TrafficInterceptor;
import com.cisco.gctechops.wellnesshub.interceptors.ViewModelInterceptor;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.MessageSource;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.core.annotation.Order;
import org.springframework.format.FormatterRegistry;
import org.springframework.http.CacheControl;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.*;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;
import org.springframework.web.servlet.mvc.WebContentInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Locale;
import java.util.concurrent.TimeUnit;

@Order(1)
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private BuildVersionHeaderInterceptor buildVersionHeaderInterceptor;

    @Autowired
    private TrafficInterceptor trafficInterceptor;

    @Autowired
    private ViewModelInterceptor viewModelInterceptor;

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(new StringToLocalDateConverter());
    }

    @NotNull
    @Bean
    public LocaleResolver localeResolver() {
        SessionLocaleResolver localeResolver = new SessionLocaleResolver();
        localeResolver.setDefaultLocale(Locale.ENGLISH);

        return localeResolver;
    }

    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:messages");
        messageSource.setDefaultEncoding("UTF-8");
        return messageSource;
    }

    /*@Bean
    public RateLimiterRegistry rateLimiterRegistry() {
        return RateLimiterRegistry.ofDefaults();
    }*/

    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor localeChangeInterceptor = new LocaleChangeInterceptor();
        localeChangeInterceptor.setParamName("lang");
        return localeChangeInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor());
        registry.addInterceptor(buildVersionHeaderInterceptor);
        registry
                .addInterceptor(trafficInterceptor)
                .excludePathPatterns("/gslb-probe",
                                     "/robots.txt",
                                     "/api/**",
                                     "/css/**",
                                     "/js/**",
                                     "/images/**",
                                     "/animations/**",
                                     "/favicon.png",
                                     "/favicon.ico",
                                     "/vendor/**",
                                     "/fonts/**");
        registry.addInterceptor(viewModelInterceptor);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        registry
                .addResourceHandler("/favicon.png")
                .addResourceLocations("classpath:/static/images/favicon.png")
                .setCacheControl(CacheControl
                                         .maxAge(7,
                                                 TimeUnit.DAYS)
                                         .cachePrivate());
        registry
                .addResourceHandler("/robots.txt")
                .addResourceLocations("classpath:/static/robots.txt")
                .setCacheControl(CacheControl
                                         .maxAge(7,
                                                 TimeUnit.DAYS)
                                         .cachePrivate());

        registry
                .addResourceHandler("/js/**")
                .addResourceLocations("classpath:/static/js/")
                .setCacheControl(CacheControl
                                         .maxAge(1,
                                                 TimeUnit.DAYS)
                                         .cachePrivate());

        registry
                .addResourceHandler("/vendor/**")
                .addResourceLocations("classpath:/static/vendor/")
                .setCacheControl(CacheControl
                                         .maxAge(7,
                                                 TimeUnit.DAYS)
                                         .cachePrivate());

        registry
                .addResourceHandler("/css/**")
                .addResourceLocations("classpath:/static/css/")
                .setCacheControl(CacheControl
                                         .maxAge(1,
                                                 TimeUnit.DAYS)
                                         .cachePrivate());

        registry
                .addResourceHandler("/images/**")
                .addResourceLocations("classpath:/static/images/")
                .setCacheControl(CacheControl
                                         .maxAge(7,
                                                 TimeUnit.DAYS)
                                         .cachePrivate());

        registry
                .addResourceHandler("/fonts/**")
                .addResourceLocations("classpath:/static/fonts/")
                .setCacheControl(CacheControl
                                         .maxAge(30,
                                                 TimeUnit.DAYS)
                                         .cachePrivate());

        registry
                .addResourceHandler("/animations/**")
                .addResourceLocations("classpath:/static/animations/")
                .setCacheControl(CacheControl
                                         .maxAge(7,
                                                 TimeUnit.DAYS)
                                         .cachePrivate());
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry
                .addViewController("/")
                .setViewName("index");
        registry
                .addViewController("/survey-intro")
                .setViewName("survey-intro");
        registry
                .addViewController("/methodology")
                .setViewName("methodology");
        registry
                .addViewController("/about")
                .setViewName("about");
        registry
                .addViewController("/contact")
                .setViewName("contact");
        registry
                .addViewController("/data-insights")
                .setViewName("data-insights");

        registry
                .addViewController("/digital-well-being-explorer")
                .setViewName("digital-well-being-explorer");

        /*registry
                .addViewController("/error")
                .setViewName("error");*/

        registry
                .addViewController("/data-confidentiality")
                .setViewName("data-confidentiality");
    }


    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        return new RequestBasedCorsConfigurationSource();
    }

    @Bean
    WebContentInterceptor webChangeInterceptor() {
        var webContentInterceptor = new WebContentInterceptor();
        //webContentInterceptor.setCacheSeconds(0);
        webContentInterceptor.setSupportedMethods("GET",
                                                  "POST",
                                                  "PUT",
                                                  "DELETE");
        return webContentInterceptor;
    }

}