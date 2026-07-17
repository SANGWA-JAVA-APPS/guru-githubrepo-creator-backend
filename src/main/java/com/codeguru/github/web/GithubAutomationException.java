package com.codeguru.github.web;

public class GithubAutomationException extends RuntimeException {

    public GithubAutomationException(String message) {
        super(message);
    }

    public GithubAutomationException(String message, Throwable cause) {
        super(message, cause);
    }
}
