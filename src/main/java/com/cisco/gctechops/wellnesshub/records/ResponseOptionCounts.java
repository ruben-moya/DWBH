package com.cisco.gctechops.wellnesshub.records;

import java.util.List;


public record ResponseOptionCounts(String questionId, List<ResponseOptionCount> options, long totalResponses) {

}
