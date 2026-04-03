package com.cisco.gctechops.wellnesshub.config;

import java.util.Collections;

import com.cisco.gctechops.wellnesshub.flows.CustomFlowUrlHandler;
import com.cisco.gctechops.wellnesshub.flows.SurveyFlowHandler;
import com.cisco.gctechops.wellnesshub.interceptors.BuildVersionHeaderInterceptor;
import com.cisco.gctechops.wellnesshub.interceptors.TrafficInterceptor;
import com.cisco.gctechops.wellnesshub.listeners.LoggingFlowExecutionListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.core.annotation.Order;
import org.springframework.validation.Validator;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.webflow.config.AbstractFlowConfiguration;
import org.springframework.webflow.context.servlet.DefaultFlowUrlHandler;
import org.springframework.webflow.context.servlet.FlowUrlHandler;
import org.springframework.webflow.definition.registry.FlowDefinitionRegistry;
import org.springframework.webflow.engine.builder.support.FlowBuilderServices;
import org.springframework.webflow.execution.FlowExecutionListener;
import org.springframework.webflow.executor.FlowExecutor;
import org.springframework.webflow.mvc.builder.MvcViewFactoryCreator;
import org.springframework.webflow.mvc.servlet.FlowHandlerAdapter;
import org.springframework.webflow.mvc.servlet.FlowHandlerMapping;
import org.springframework.webflow.security.SecurityFlowExecutionListener;

@Order(2)
@Configuration
public class WebFlowConfig extends AbstractFlowConfiguration implements WebMvcConfigurer {
    @Value("${application.session.parameterName}")
    private String sessionParameterName;

    @Autowired
    private ThymeleafConfig thymeleafConfig;
    @Autowired
    private BuildVersionHeaderInterceptor buildVersionHeaderInterceptor;
    @Autowired
    private TrafficInterceptor trafficInterceptor;

    @Bean
    public FlowExecutor flowExecutor() {
        return getFlowExecutorBuilder(flowRegistry())
                .addFlowExecutionListener(new LoggingFlowExecutionListener(),
                                          "survey")
                .addFlowExecutionListener(new SecurityFlowExecutionListener(),
                                          "survey")
                .build();
    }

    @Bean
    public FlowDefinitionRegistry flowRegistry() {
        return getFlowDefinitionRegistryBuilder(flowBuilderServices())
                .setBasePath("classpath:/flows")
                .addFlowLocation("/survey-flow.xml",
                                 "survey")
                .build();
    }


    @Bean
    public FlowBuilderServices flowBuilderServices() {
        return getFlowBuilderServicesBuilder()
                .setViewFactoryCreator(mvcViewFactoryCreator())
                .setValidator(validator())
                .build();
    }

    @Bean
    public MvcViewFactoryCreator mvcViewFactoryCreator() {
        MvcViewFactoryCreator factoryCreator = new MvcViewFactoryCreator();
        factoryCreator.setViewResolvers(Collections.singletonList(this.thymeleafConfig.thymeleafViewResolver()));
        factoryCreator.setUseSpringBeanBinding(true);
        return factoryCreator;
    }


    private MessageSource messageSource() {
        ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("messages"); // Name of your properties file without the .properties extension
        messageSource.setDefaultEncoding("UTF-8");
        return messageSource;
    }

    // Define the LocalValidatorFactoryBean bean which will use the JSR-303 validator
    @Bean
    public LocalValidatorFactoryBean validator() {
        LocalValidatorFactoryBean localValidatorFactoryBean = new LocalValidatorFactoryBean();
        localValidatorFactoryBean.setValidationMessageSource(messageSource());
        return localValidatorFactoryBean;
    }

    @Bean
    public FlowHandlerMapping flowHandlerMapping() {
        FlowHandlerMapping handlerMapping = new FlowHandlerMapping();
        handlerMapping.setOrder(-1);
        handlerMapping.setFlowRegistry(flowRegistry());
        handlerMapping.setFlowUrlHandler(flowUrlHandler());
        handlerMapping.setInterceptors(buildVersionHeaderInterceptor,
                                       trafficInterceptor);

        return handlerMapping;
    }

    @Bean
    public FlowUrlHandler flowUrlHandler() {
        return new DefaultFlowUrlHandler();
    }

    @Bean
    public FlowHandlerAdapter flowHandlerAdapter() {
        FlowHandlerAdapter handlerAdapter = new FlowHandlerAdapter();
        handlerAdapter.setFlowExecutor(flowExecutor());
        handlerAdapter.setFlowUrlHandler(customFlowUrlHandler());
        handlerAdapter.setSaveOutputToFlashScopeOnRedirect(false);
        return handlerAdapter;
    }

    @Bean
    public CustomFlowUrlHandler customFlowUrlHandler() {
        return new CustomFlowUrlHandler(sessionParameterName);
    }

    @Bean(name = "survey")
    public SurveyFlowHandler surveyFlowHandler() {
        return new SurveyFlowHandler();
    }


    // Optionally, you can configure the validator to be used by Spring MVC for validating @Controller inputs
    @Bean
    public Validator getValidator() {
        return validator();
    }

}
