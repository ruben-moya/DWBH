package com.cisco.gctechops.wellnesshub.repository;

import com.cisco.gctechops.wellnesshub.documents.BlockedIP;
import org.bson.types.ObjectId;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface BlockedIPRepository extends MongoRepository<BlockedIP, ObjectId> {
    @Query("{ 'active' : true }")
    @NotNull List<BlockedIP> findAllActive();
}
