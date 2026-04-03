package com.cisco.gctechops.wellnesshub.dto;

import com.cisco.gctechops.wellnesshub.documents.DataDocument;
import com.cisco.gctechops.wellnesshub.records.DataStats;

import java.util.List;

public record DataDto(List<DataDocument> items, DataStats stats) {
}
