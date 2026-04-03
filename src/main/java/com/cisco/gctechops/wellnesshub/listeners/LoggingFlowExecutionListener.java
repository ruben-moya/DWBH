package com.cisco.gctechops.wellnesshub.listeners;

import lombok.extern.slf4j.Slf4j;
import org.springframework.webflow.core.collection.AttributeMap;
import org.springframework.webflow.core.collection.MutableAttributeMap;
import org.springframework.webflow.definition.FlowDefinition;
import org.springframework.webflow.definition.StateDefinition;
import org.springframework.webflow.definition.TransitionDefinition;
import org.springframework.webflow.execution.*;

@Slf4j
public class LoggingFlowExecutionListener implements FlowExecutionListener {

    // implement all methods from FlowExecutionListener interface
    @Override
    public void requestSubmitted(RequestContext context) {
        log.info("Request submitted: {}",
                 context);
    }


    @Override
    public void sessionCreating(RequestContext context, FlowDefinition definition) {
        log.info("Session creating. Context {}",
                 context);
    }


    @Override
    public void sessionStarting(RequestContext context, FlowSession session, MutableAttributeMap<?> input) {
        log.info("Session starting. Context {} Session {} Input {}",
                 context,
                 session,
                 input);
    }


    @Override
    public void sessionStarted(RequestContext context, FlowSession session) {
        log.info("Session started. Context {} Session {}",
                 context,
                 session);
    }

    @Override
    public void eventSignaled(RequestContext context, Event event) {
        log.info("Event signaled. Context {} Event {}",
                 context,
                 event);
    }


    @Override
    public void transitionExecuting(RequestContext context, TransitionDefinition transition) {
        log.info("Transition executing. Context {} Transition {}",
                 context,
                 transition);
    }


    @Override
    public void stateEntering(RequestContext context, StateDefinition state) throws EnterStateVetoException {
        log.info("State entering. Context {} State {}",
                 context,
                 state);
    }


    @Override
    public void stateEntered(RequestContext context, StateDefinition previousState, StateDefinition state) {
        log.info("State entered. Context {} Previous state {} State {}",
                 context,
                 previousState,
                 state);
    }


    @Override
    public void viewRendering(RequestContext context, View view, StateDefinition viewState) {
        log.info("View rendering. Context {} View {} State {}",
                 context,
                 view,
                 viewState);
    }


    @Override
    public void viewRendered(RequestContext context, View view, StateDefinition viewState) {
        log.info("View rendered. Context {} View {} ViewState {}",
                 context,
                 view,
                 viewState);
    }


    @Override
    public void paused(RequestContext context) {
        log.info("Paused. Context {}",
                 context);
    }


    @Override
    public void resuming(RequestContext context) {
        log.info("Resuming. Context {}",
                 context);
    }


    @Override
    public void sessionEnding(RequestContext context, FlowSession session, String outcome, MutableAttributeMap<?> output) {
        log.info("Session ending. Context {} Session {} Outcome {} Output {}",
                 context,
                 session,
                 outcome,
                 output);
    }


    @Override
    public void sessionEnded(RequestContext context, FlowSession session, String outcome, AttributeMap<?> output) {
        log.info("Session ended. {} Session {} Outcome {} Output {}",
                 context,
                 session,
                 outcome,
                 output);
    }

    @Override
    public void exceptionThrown(RequestContext context, FlowExecutionException exception) {
        log.info("Exception thrown. Context {} Exception {}",
                 context,
                 exception);
    }

}