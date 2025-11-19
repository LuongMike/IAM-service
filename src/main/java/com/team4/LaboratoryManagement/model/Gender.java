package com.team4.LaboratoryManagement.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Enumeration representing gender options for users.
 * Supports JSON serialization/deserialization with case-insensitive parsing.
 */
public enum Gender {
    MALE,
    FEMALE,
    OTHER;


    /**
     * Creates a Gender enum from a string value.
     * Supports case-insensitive parsing and handles null values.
     *
     * @param value the string value to parse
     * @return the corresponding Gender enum, or null if value is null
     */
    @JsonCreator
    public static Gender fromString(String value) {
        return value == null ? null : Gender.valueOf(value.trim().toUpperCase());
    }

    /**
     * Returns the string representation for JSON serialization.
     *
     * @return the enum name
     */
    @JsonValue
    public String toValue() {
        return name();
    }
}
