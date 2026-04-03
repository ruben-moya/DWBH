package com.cisco.gctechops.wellnesshub.models;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.Locale;

@Getter
@Setter
public class LocalizedString implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull
    private String string;
    @NotNull
    private Locale locale;

    public LocalizedString() {
        this.string = "";
        this.locale = Locale.ENGLISH;
    }

    public LocalizedString(String string, Locale locale) {
        this.string = string;
        this.locale = locale;
    }

    public LocalizedString(String string, String locale) {
        this.string = string;
        this.locale = Locale.forLanguageTag(locale);
    }

    public LocalizedString(String string) {
        this.string = string;
        this.locale = Locale.ENGLISH;
    }

    public void setLocale(String locale) {
        this.locale = Locale.forLanguageTag(locale);
    }
}
