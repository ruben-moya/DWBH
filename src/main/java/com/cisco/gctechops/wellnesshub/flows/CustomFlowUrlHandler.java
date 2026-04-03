package com.cisco.gctechops.wellnesshub.flows;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.webflow.context.servlet.DefaultFlowUrlHandler;
import org.springframework.webflow.core.collection.LocalParameterMap;
import org.springframework.webflow.core.collection.ParameterMap;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RequiredArgsConstructor
@Slf4j
public class CustomFlowUrlHandler extends DefaultFlowUrlHandler {

    private final String sessionIdParameterName;

    @Override
    public String createFlowExecutionUrl(String flowId, String flowExecutionKey, HttpServletRequest request) {
        HttpSession session = Optional
                .ofNullable(request.getSession(false))
                .orElseThrow(() -> new IllegalStateException("Session is required"));

        String sessionId = session.getId();

        log.info("Creating flow execution URL for flowId: {}, flowExecutionKey: {}, sessionId: {}",
                 flowId,
                 flowExecutionKey,
                 sessionId);

        String flowExecutionUrl = super.createFlowExecutionUrl(flowId,
                                                  flowExecutionKey,
                                                  request);

        session.setAttribute("lastFlowExecutionUrl",
                             flowExecutionUrl);

        return flowExecutionUrl + "&" + sessionIdParameterName + "=" + sessionId;
    }
}