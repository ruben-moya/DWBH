package com.cisco.gctechops.wellnesshub.services;

import com.cisco.gctechops.wellnesshub.documents.SurveyResponseDocument;
import com.cisco.gctechops.wellnesshub.repository.SurveyResponseRepository;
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
import java.util.Map;
import java.util.Set;

@Service
public class CsvExportService {

    @Autowired
    private SurveyResponseRepository surveyResponseRepository;

    public byte[] exportToCsv() throws IOException {
        List<SurveyResponseDocument> documents = surveyResponseRepository.findAll();
        List<Map<String, String>> flatDocuments = documents
                .stream()
                .map(SurveyResponseDocument::toCsvRecord)
                .toList();
        CSVFormat csvFormat = CSVFormat.DEFAULT
                .builder()
                .setQuoteMode(org.apache.commons.csv.QuoteMode.ALL) // Quote all values
                .setEscape('\\')
                .setRecordSeparator("\r\n")
                .build();


        try (ByteArrayOutputStream out = new ByteArrayOutputStream(); OutputStreamWriter writer = new OutputStreamWriter(out); CSVPrinter csvPrinter = new CSVPrinter(writer,
                                                                                                                                                                      csvFormat)) {
            // Write the BOM
            out.write(new byte[]{
                    (byte) 0xEF,
                    (byte) 0xBB,
                    (byte) 0xBF
            });
            if (!flatDocuments.isEmpty()) {
                csvPrinter.printRecord(getCsvHeaders(flatDocuments));

                for (Map<String, String> flatDoc : flatDocuments) {
                    csvPrinter.printRecord(flatDoc.values());
                }
            }
            // Ensure all data is written to the ByteArrayOutputStream
            csvPrinter.flush();

            return out.toByteArray();
        }
    }

    public String createFileName() {
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss");
        String dateTimeToken = LocalDateTime
                .now()
                .format(dateFormat);
        return "survey-responses-" + dateTimeToken + ".csv";
    }

    private Set<String> getCsvHeaders(List<Map<String, String>> flatDocuments) {
        return flatDocuments
                .stream()
                .max((a, b) -> Integer.compare(a.size(),
                                               b.size()))
                .map(Map::keySet)
                .orElseThrow();
    }
}