package com.cisco.gctechops.wellnesshub.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class MessageService {
    @Autowired
    private MessageSource messageSource;

    public String getMessage(String code, Locale locale) {
        try {
            return messageSource.getMessage(code,
                                            null,
                                            locale);
        } catch (NoSuchMessageException e) {
            return messageSource.getMessage(code,
                                            null,
                                            Locale.ENGLISH);
        } catch (Exception e) {
            return e.getMessage();
        }
    }
}
