package com.cisco.gctechops.wellnesshub.services;

import com.cisco.gctechops.wellnesshub.documents.BlockedIP;
import com.cisco.gctechops.wellnesshub.repository.BlockedIPRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BlockedIPService {
    @Autowired
    private BlockedIPRepository blockedIPRepository;

    @Cacheable(value = "blockedIPs", cacheManager = "cacheManager", key = "'blockedIPs'")
    public List<BlockedIP> getBlockedIPs() {
        return blockedIPRepository.findAllActive();
    }
}
