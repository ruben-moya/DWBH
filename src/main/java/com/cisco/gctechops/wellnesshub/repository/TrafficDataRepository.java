package com.cisco.gctechops.wellnesshub.repository;

import com.cisco.gctechops.wellnesshub.documents.TrafficData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TrafficDataRepository extends MongoRepository<TrafficData, String> {
}

