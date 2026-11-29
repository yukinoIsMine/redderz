package com.redder.shop.common;

import lombok.Getter;

/** Thrown when a value that must be unique (like a category name) is already taken. */
@Getter
public class DuplicateValueException extends RuntimeException {

    /** The form field to show the error next to, for example "name". */
    private final String field;

    public DuplicateValueException(String field, String message) {
        super(message);
        this.field = field;
    }

	public String getField() {
		return field;
	}
}
