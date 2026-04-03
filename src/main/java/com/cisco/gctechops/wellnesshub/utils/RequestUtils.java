package com.cisco.gctechops.wellnesshub.utils;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

import java.util.Enumeration;

@Slf4j
public class RequestUtils {
    public static void logAttributes(HttpServletRequest request) {
        Enumeration<String> attributeNames = request.getAttributeNames();
        while (attributeNames.hasMoreElements()) {
            String name = attributeNames.nextElement();
            log.info("Attribute name: {}",
                     name);
            Object value = request.getAttribute(name);
            log.info("Attribute value: {}",
                     value);
        }
    }
}
