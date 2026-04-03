package com.cisco.gctechops.wellnesshub.enums;

import lombok.Getter;

@Getter
public enum IncomeResponse {
    VERY_MUCH_SO("Very much so"),
    MOSTLY_YES("Mostly yes"),
    COULD_BE_BETTER("Could be better"),
    I_STRUGGLE("I struggle");
    private final String label;

    IncomeResponse(String label) {
        this.label = label;
    }
    public static IncomeResponse fromString(String name) {

        for (IncomeResponse incomeResponse : IncomeResponse.values()) {
            if (incomeResponse.getLabel().equals(name)) {
                return incomeResponse;
            }
        }
        return null;
    }
}
