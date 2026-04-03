package com.cisco.gctechops.wellnesshub.records;

import com.cisco.gctechops.wellnesshub.models.LocalizedString;
import com.cisco.gctechops.wellnesshub.models.SurveyQuestion;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public record ResponseOptionStats(String optionId, List<LocalizedString> optionLabel, double total, double percentage, long score,
                                  double scorePercentage) implements Serializable {
    public String percentageAsString() {
        return percentageAsString(2);
    }

    public String percentageAsString(int precision) {
        return String.format("%." + precision + "f",
                             percentage) + '%';
    }

    public String scorePercentageAsString() {
        return String.format("%.0f",
                             scorePercentage) + '%';
    }

    public String getEnglishOptionLabel() {
        return optionLabel
                .stream()
                .filter(localizedString -> localizedString
                        .getLocale()
                        .equals(Locale.ENGLISH))
                .findFirst()
                .map(LocalizedString::getString)
                .orElse("");
    }

    public String optionLabel(Locale locale) {
        return optionLabel
                .stream()
                .filter(localizedString -> localizedString
                        .getLocale()
                        .getLanguage()
                        .equals(locale.getLanguage()))
                .findFirst()
                .map(LocalizedString::getString)
                .orElse(getEnglishOptionLabel());
    }

    public boolean isEqual(String optionId) {
        if (Objects.isNull(optionId)) {
            return false;
        }
        return this.optionId.equals(optionId);
    }

    public boolean isOnList(List<String> listOfOptionIds) {
        return listOfOptionIds
                .stream()
                .anyMatch(this::isEqual);
    }
}

