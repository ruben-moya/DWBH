package com.cisco.gctechops.wellnesshub.enums;

import lombok.Getter;

@Getter
public enum AgeGroup {
    Y0T18("Less than 18"),
    Y18T25("18-25"),
    Y26T64("26-64"),
    Y_GE65("65 and over");

    private final String label;

    AgeGroup(String label) {
        this.label = label;
    }

    public static AgeGroup fromString(String name) {

        for (AgeGroup ageGroup : AgeGroup.values()) {
            if (ageGroup.getLabel().equals(name)) {
                return ageGroup;
            }
        }
        return null;
    }
}
