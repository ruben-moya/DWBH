package com.cisco.gctechops.wellnesshub.models;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.lang.NonNull;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Getter
@Setter
@Slf4j
public class ResponseOption implements Serializable {
    @NonNull
    String id;

    @NonNull
    List<LocalizedString> label;

    public ResponseOption() {
        this.id = "";
        this.label = new ArrayList<>();
    }

    public ResponseOption(@NonNull String id, @NotNull List<LocalizedString> label) {
        this.id = idFromString(id);
        this.label = label;

    }

    public ResponseOption(@NotNull List<LocalizedString> label) {
        String idString = label
                .stream()
                .filter(localizedLabel -> localizedLabel
                        .getLocale()
                        .equals(Locale.ENGLISH))
                .findFirst()
                .map(LocalizedString::getString)
                .orElseThrow();
        this.id = idFromString(idString);
        this.label = label;

    }

    public ResponseOption(@NonNull String id, @NotNull String label) {
        this.id = idFromString(id);
        this.label = new ArrayList<>();
        this.label.add(new LocalizedString(label));
    }

    public ResponseOption(@NonNull String id) {
        this.id = idFromString(id);
        this.label = new ArrayList<>();
        this.label.add(new LocalizedString(id));
    }

    public List<LocalizedString> getLabelList() {
        return label;
    }

    public String getLabel() {
        return label
                .stream()
                .filter(localizedLabel -> localizedLabel
                        .getLocale()
                        .equals(Locale.ENGLISH))
                .findFirst()
                .map(LocalizedString::getString)
                .orElse("");
    }

    public String getLabel(Locale locale) {
        return label
                .stream()
                .filter(localizedLabel -> localizedLabel
                        .getLocale()
                        .getLanguage()
                        .equals(locale.getLanguage()))
                .findFirst()
                .map(LocalizedString::getString)
                .orElse(getLabel());
    }

    public boolean isLte(String otherId) {
        if (Objects.isNull(otherId)) {
            return false;
        }
        try {
            return Integer.parseInt(this.id) <= Float.parseFloat(otherId);
        } catch (NumberFormatException e) {
            log.info("Failed to parse value as number: {}",
                     e.getMessage());
            return false;
        }
    }

    public boolean isEqual(String otherId) {
        if (Objects.isNull(otherId)) {
            return false;
        }
        return this.id.equals(otherId);
    }

    public boolean isOnList(List<String> list) {
        return list
                .stream()
                .anyMatch(this::isEqual);
    }

    static String idFromString(String text) {
        String id = text
                .replaceAll("[^a-zA-Z0-9_]",
                            "_")
                .toLowerCase();

        // Replace multiple consecutive underscores with a single underscore
        id = id.replaceAll("_+",
                           "_");

        // Remove trailing underscores
        id = id.replaceAll("_$",
                           "");

        // Remove leading underscores
        id = id.replaceAll("^_",
                           "");

        return StringUtils.left(id,
                                100);
    }

    public ResponseOptionRecord toRecord() {
        return new ResponseOptionRecord(id,
                                        getLabel());
    }

    public record ResponseOptionRecord(String id, String labelEn) implements Serializable {
    }
}
