package com.cisco.gctechops.wellnesshub.services;

import com.cisco.gctechops.wellnesshub.documents.TrafficData;
import com.cisco.gctechops.wellnesshub.dto.AnonymizedTrafficDataDto;
import com.cisco.gctechops.wellnesshub.repository.TrafficDataRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class TrafficDataExportService {

    @Autowired
    private TrafficDataRepository trafficDataRepository;

    /**
     * Maps stored traffic rows to export DTOs. IP fields are already anonymised at ingest.
     */
    public AnonymizedTrafficDataDto toExportDto(TrafficData trafficData) {
        AnonymizedTrafficDataDto dto = new AnonymizedTrafficDataDto();
        dto.setId(trafficData.getId());
        dto.setAnonymizedIpHash(trafficData.getIpAddress());
        dto.setAnonymizedXForwardedForHash(trafficData.getXForwardedFor());
        dto.setUri(trafficData.getUri());
        dto.setTimestamp(trafficData.getTimestamp());
        dto.setSessionId(trafficData.getSessionId());
        dto.setLocale(trafficData.getLocale());
        dto.setQueryString(trafficData.getQueryString());
        dto.setUserAgent(trafficData.getUserAgent());
        dto.setMethod(trafficData.getMethod());
        return dto;
    }

    /**
     * Exports all traffic data to CSV (IP fields are anonymized in DB).
     */
    public byte[] exportToCsv() throws IOException {
        List<TrafficData> trafficDataList = trafficDataRepository.findAll();
        List<AnonymizedTrafficDataDto> rows = trafficDataList.stream()
                .map(this::toExportDto)
                .toList();

        CSVFormat csvFormat = CSVFormat.DEFAULT
                .builder()
                .setHeader("ID", "Anonymized IP Hash", "Anonymized X-Forwarded-For Hash",
                          "URI", "Timestamp", "Session ID", "Locale",
                          "Query String", "User Agent", "Method")
                .setQuoteMode(org.apache.commons.csv.QuoteMode.ALL)
                .setEscape('\\')
                .setRecordSeparator("\r\n")
                .build();

        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             OutputStreamWriter writer = new OutputStreamWriter(out);
             CSVPrinter csvPrinter = new CSVPrinter(writer, csvFormat)) {

            out.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});

            for (AnonymizedTrafficDataDto data : rows) {
                csvPrinter.printRecord(
                        data.getId(),
                        data.getAnonymizedIpHash(),
                        data.getAnonymizedXForwardedForHash(),
                        data.getUri(),
                        data.getTimestamp(),
                        data.getSessionId(),
                        data.getLocale(),
                        data.getQueryString(),
                        data.getUserAgent(),
                        data.getMethod()
                );
            }

            csvPrinter.flush();
            return out.toByteArray();
        }
    }

    public String createFileName() {
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss");
        String dateTimeToken = LocalDateTime.now().format(dateFormat);
        return "traffic-data-anonymized-" + dateTimeToken + ".csv";
    }
}
