package com.cisco.gctechops.wellnesshub.listeners;

import com.mongodb.MongoCommandException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.data.mapping.context.MappingContext;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.IndexOperations;
import org.springframework.data.mongodb.core.index.IndexResolver;
import org.springframework.data.mongodb.core.index.MongoPersistentEntityIndexResolver;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoPersistentEntity;
import org.springframework.data.mongodb.core.mapping.MongoPersistentProperty;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ContextRefreshedEventListener {
    @Autowired
    private MongoTemplate mongoTemplate;

    @Value("${spring.data.mongodb.primary.initIndicesAfterStartup}")
    private boolean initIndicesAfterStartup;

    @EventListener(org.springframework.context.event.ContextRefreshedEvent.class)
    public void initIndicesAfterStartup() {
        if (!initIndicesAfterStartup) {
            log.info("Skipping index initialization");
            return;
        }
        log.info("Initializing indices");
        MappingContext<? extends MongoPersistentEntity<?>, MongoPersistentProperty> mappingContext = mongoTemplate
                .getConverter().getMappingContext();
        IndexResolver resolver = new MongoPersistentEntityIndexResolver(mappingContext);

        // consider only entities that are annotated with @Document
        mappingContext.getPersistentEntities()
                .stream()
                .filter(it -> it.isAnnotationPresent(Document.class))
                .forEach(it -> {
                    log.info("Creating indices for " + it.getType().getSimpleName());
                    IndexOperations indexOps = mongoTemplate.indexOps(it.getType());
                    try {
                        resolver.resolveIndexFor(it.getType()).forEach(indexOps::ensureIndex);
                    } catch(MongoCommandException e) {
                        log.warn("Index already exists: " + e.getMessage());
                    }
                });
    }
}
