package com.cisco.gctechops.wellnesshub.config;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;

import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;

@Configuration
@Profile("local")
@Slf4j
public class LocalMongoConfig extends AbstractMongoClientConfiguration {

    @Value("${application.mongodb.host}")
    private String host;

    @Value("${application.mongodb.dbname}")
    private String dbname;


    @NotNull
    @Override
    protected String getDatabaseName() {
        return dbname;
    }

    private ConnectionString getConnectionString() {
        String connectionString = "mongodb://" + host + "/" + dbname;
        log.info("Connection String: {}", connectionString);
        return new ConnectionString(connectionString);
    }

    @Override
    protected void configureClientSettings(MongoClientSettings.Builder builder) {
        builder.applyConnectionString(getConnectionString());
    }
}
