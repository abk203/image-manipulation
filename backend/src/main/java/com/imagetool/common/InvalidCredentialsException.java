package com.imagetool.common;

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() { super("Incorrect username or password"); }
}
