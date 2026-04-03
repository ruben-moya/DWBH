package com.cisco.gctechops.wellnesshub.documents;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Getter
@Setter
@Document(collection = "blocked_ips")
public class BlockedIP {
    @MongoId
    private String id;
    private String ip;
    private String reason;
    private LocalDateTime createdAt;
    @Indexed
    private boolean active = true;

    public BlockedIP() {
        this.ip = "";
        this.reason = "";
        this.createdAt = LocalDateTime.now(ZoneOffset.UTC);
    }

    public BlockedIP(String ip, String reason, LocalDateTime createdAt, boolean active) {
        this.ip = ip;
        this.reason = reason;
        this.createdAt = createdAt;
        this.active = active;
    }
}
