package com.cisco.gctechops.wellnesshub.config;

import com.cyberark.conjur.springboot.annotations.ConjurValue;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import lombok.extern.log4j.Log4j;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;

import java.util.Collections;
import java.util.concurrent.TimeUnit;

@Configuration
@Profile({
        "default",
        "dev",
        "stage",
        "prod"
})
@Slf4j
public class MongoConfig extends AbstractMongoClientConfiguration {

    @Value("${application.mongodb.host}")
    private String host;

    @Value("${application.mongodb.dbname}")
    private String dbname;

    @Value("${application.mongodb.min-pool-size}")
    private int minPoolSize;

    @Value("${application.mongodb.max-pool-size}")
    private int maxPoolSize;

    @Value("${application.mongodb.max-pool-life-time-seconds}")
    private int maxPoolLifeTime;

    @Value("${application.mongodb.max-wait-time}")
    private int maxWaitTime;

    @Value("${application.mongodb.maintenance-frequency-days}")
    private int maintenanceFrequency;

    @Value("${application.mongodb.maintenance-initial-delay-minutes}")
    private int maintenanceInitialDelay;

    @Value("${application.mongodb.max-connection-idle-time-seconds}")
    private int maxConnectionIdleTime;

    @ConjurValue(key = "comms/gctechops/db-credentials/oecd-wellness-hub/db-password")
    private byte[] password;

    @ConjurValue(key = "comms/gctechops/db-credentials/oecd-wellness-hub/db-username")
    private byte[] username;

    @NotNull
    @Override
    protected String getDatabaseName() {
        return "wellness_hub";
    }

    private ConnectionString getConnectionString() {
        String connectionString = "mongodb+srv://" + new String(username) + ":" + new String(password) + "@" + host + "/" + dbname + "?ssl=true";
        log.info("Connection String: {}",
                 connectionString);
        return new ConnectionString(connectionString);
    }

    @Override
    protected void configureClientSettings(MongoClientSettings.Builder builder) {
        builder.applyConnectionString(getConnectionString());
        builder.applyToConnectionPoolSettings(settings -> {

            settings
                    .maxConnectionLifeTime(maxPoolLifeTime,
                                           TimeUnit.SECONDS)
                    .minSize(minPoolSize)
                    .maxSize(maxPoolSize)
                    .maintenanceFrequency(maintenanceFrequency,
                                          TimeUnit.DAYS)
                    .maintenanceInitialDelay(maintenanceInitialDelay,
                                             TimeUnit.MINUTES)
                    .maxConnectionIdleTime(maxConnectionIdleTime,
                                           TimeUnit.SECONDS)
                    .maxWaitTime(maxWaitTime,
                                 TimeUnit.SECONDS);
        });
    }
}
