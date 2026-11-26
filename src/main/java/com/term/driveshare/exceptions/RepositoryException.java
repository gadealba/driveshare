package com.term.driveshare.exceptions;

public class RepositoryException extends Exception {
    public RepositoryException(String message,Throwable cause) {super(message, cause);} // informs users that the repository wasnt accessable.
}
