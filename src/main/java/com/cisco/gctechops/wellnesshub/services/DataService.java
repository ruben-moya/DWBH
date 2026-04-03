package com.cisco.gctechops.wellnesshub.services;

import com.cisco.gctechops.wellnesshub.documents.DataDocument;
import com.cisco.gctechops.wellnesshub.records.DataStats;
import com.cisco.gctechops.wellnesshub.records.Locations;
import com.cisco.gctechops.wellnesshub.repository.DataRepository;
import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DataService {
    @Autowired
    private DataRepository dataRepository;

    public DataStats getStats(List<DataDocument> data) {
        DescriptiveStatistics descriptiveStatistics = new DescriptiveStatistics();
        data.forEach(item -> descriptiveStatistics.addValue(item
                                                                    .getObservationValue()
                                                                    .doubleValue()));
        return new DataStats(descriptiveStatistics.getMean(),
                             descriptiveStatistics.getPercentile(50),
                             descriptiveStatistics.getPercentile(90));
    }

    public List<DataDocument> aggregateLatestBy(String indicator, String series, String education, String parentEducation, String sex, String age,
                                                String income, String emp, String area, String industry, String firmSize, String type, String unit,
                                                String measure) {
        return dataRepository.aggregateLatestBy(indicator,
                                                series,
                                                education,
                                                parentEducation,
                                                sex,
                                                age,
                                                income,
                                                emp,
                                                area,
                                                industry,
                                                firmSize,
                                                type,
                                                unit,
                                                measure);
    }
}
