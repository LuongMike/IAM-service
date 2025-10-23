package com.team4.LaboratoryManagement.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Gender {
    MALE,
    FEMALE,
    OTHER;


    @JsonCreator
    public static com.team4.LaboratoryManagement.model.Gender fromString(String value) {
        return value == null ? null : com.team4.LaboratoryManagement.model.Gender.valueOf(value.trim().toUpperCase());
    }

    @JsonValue
    public String toValue() {
        return name();
    }
}
