package com.cisco.gctechops.wellnesshub.controllers.rest;

import com.cisco.gctechops.wellnesshub.documents.DataDocument;
import com.cisco.gctechops.wellnesshub.dto.DataDto;
import com.cisco.gctechops.wellnesshub.dto.DataMatchRequestDto;
import com.cisco.gctechops.wellnesshub.models.ApiResponse;
import com.cisco.gctechops.wellnesshub.records.DataStats;
import com.cisco.gctechops.wellnesshub.records.Locations;
import com.cisco.gctechops.wellnesshub.services.DataService;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/data"})
@Slf4j
@RateLimiter(name = "RestApiLimiter")
public class DataApiController {

    @Autowired
    private DataService dataService;

    @PostMapping({""})
    public ResponseEntity<ApiResponse<DataDto>> getData(@RequestBody DataMatchRequestDto dataMatchRequestDto) {
        List<DataDocument> data = this.dataService.aggregateLatestBy(dataMatchRequestDto.getIID(),
                                                                     dataMatchRequestDto.getSERIES(),
                                                                     dataMatchRequestDto.getEDUC(),
                                                                     dataMatchRequestDto.getP_EDUC(),
                                                                     dataMatchRequestDto.getSEX(),
                                                                     dataMatchRequestDto.getAGE(),
                                                                     dataMatchRequestDto.getINCOME(),
                                                                     dataMatchRequestDto.getEMP(),
                                                                     dataMatchRequestDto.getAREA(),
                                                                     dataMatchRequestDto.getINDUSTRY(),
                                                                     dataMatchRequestDto.getFIRM_SIZE(),
                                                                     dataMatchRequestDto.getTYPE(),
                                                                     dataMatchRequestDto.getUNIT(),
                                                                     dataMatchRequestDto.getMEASURE());
        DataStats stats = this.dataService.getStats(data);
        return ResponseEntity.ok(new ApiResponse<>(new DataDto(data, stats)));
    }
}
