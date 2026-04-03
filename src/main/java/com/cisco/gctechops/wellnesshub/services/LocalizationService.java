package com.cisco.gctechops.wellnesshub.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
public class LocalizationService {

    @Autowired
    private MessageSource messageSource;

    public String getLocalizedMessage(String key) {
        return messageSource.getMessage(key,
                                        null,
                                        LocaleContextHolder.getLocale());
    }

    public String getLocalizedMessage(String key, Object[] args) {
        return messageSource.getMessage(key,
                                        args,
                                        LocaleContextHolder.getLocale());
    }
}
