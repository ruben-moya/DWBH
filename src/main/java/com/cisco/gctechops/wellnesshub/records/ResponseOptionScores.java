package com.cisco.gctechops.wellnesshub.records;

import java.util.List;


public record ResponseOptionScores(String questionId, List<ResponseOptionScore> options, long totalResponses) {

}
