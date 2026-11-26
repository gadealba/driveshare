package com.term.driveshare.exceptions;

public class RepositoryException extends RuntimeException {
    public RepositoryException(String message,Throwable cause) {super(message, cause);} // informs users that the repository wasnt accessable.
}
