package com.studenthub.util;

/** A problem the user can fix (wrong input, order already taken...). The message is shown on the page. */
public class AppError extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public AppError(String message) { super(message); }
}
