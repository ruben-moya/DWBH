package com.cisco.gctechops.wellnesshub.services;

import com.cisco.gctechops.wellnesshub.documents.AllowedIP;
import com.cisco.gctechops.wellnesshub.documents.BlockedIP;
import com.cisco.gctechops.wellnesshub.repository.AllowedIPRepository;
import com.cisco.gctechops.wellnesshub.repository.BlockedIPRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AllowedIPService {
    @Autowired
    private AllowedIPRepository allowedIPRepository;

    @Cacheable(value = "allowedIPs", cacheManager = "cacheManager", key = "'allowedIPs'")
    public List<AllowedIP> getAllowedIPs() {
        return allowedIPRepository.findAllActive();
    }

}
