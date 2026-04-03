package com.cisco.gctechops.wellnesshub.utils;

import javax.annotation.Nullable;
import java.util.Optional;

public class CsvUtils {

    public static String toString(@Nullable Object object) {
        return Optional
                .ofNullable(object)
                .map(Object::toString)
                .orElse("");
    }
}
