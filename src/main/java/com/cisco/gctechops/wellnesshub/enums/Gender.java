package com.cisco.gctechops.wellnesshub.enums;

import lombok.Getter;

@Getter
public enum Gender {
    FEMALE("Female"),
    MALE("Male"),
    NON_BINARY("Non-binary"),
    PREFER_NOT_TO_SAY("Prefer not to say");

    private final String label;

    Gender(String label) {
        this.label = label;
    }

    public static Gender fromString(String name) {

        for (Gender gender : Gender.values()) {
            if (gender.getLabel().equals(name)) {
                return gender;
            }
        }
        return null;
    }
}
