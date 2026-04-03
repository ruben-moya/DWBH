package com.cisco.gctechops.wellnesshub.exceptionHandlers;

import com.cisco.gctechops.wellnesshub.exceptions.RateLimitExceededException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.Arrays;
import java.util.stream.Collectors;


@Slf4j
@Order(2)
@ControllerAdvice
public class MvcExceptionHandler {
    @Value("${application.print-stack-trace}")
    private boolean printStackTrace;

    @ExceptionHandler(RateLimitExceededException.class)
    @ResponseStatus(HttpStatus.TOO_MANY_REQUESTS)
    public String handleRateLimitExceededException(RateLimitExceededException ex, Model model) {
        model.addAttribute("errorMessage",
                           "Rate limit exceeded: " + ex.getMessage());
        return "error-429"; // Return the name of the error view
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNoHandlerFoundException(NoHandlerFoundException ex, Model model) {
        model.addAttribute("errorMessage",
                           "No handler found for the request: " + ex.getRequestURL());
        return "error-404"; // Return the name of the error view
    }

    @ExceptionHandler(Exception.class)
    public String handleError(HttpServletRequest request, HttpServletResponse response, Exception e, Model model) {
        log.error("An error occurred while processing the request : {}",
                  e.getMessage());

        if (response.isCommitted()) {
            // Response is already committed, log the error and return
            log.error("Response already committed {}",
                      e.getMessage());
            return null;
        }


        model.addAttribute("errorMessage",
                           e.getMessage());

        if (!printStackTrace) {
            String stackTrace = Arrays
                    .stream(e.getStackTrace())
                    .map(StackTraceElement::toString)
                    .collect(Collectors.joining("\n"));
            model.addAttribute("stackTrace",
                               stackTrace);
        }
        return "error";
    }
}