package com.example.biblioteca.resources.exceptions;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

public class StandardError {

    @Schema(
            description = "When the error occurred",
            example = "2026-07-03T18:30:00Z"
    )
    private Instant timestamp;

    @Schema(
            description = "HTTP status code",
            example = "400"
    )
    private Integer status;

    @Schema(
            description = "HTTP error type",
            example = "Bad Request"
    )
    private String error;

    @Schema(
            description = "Error message",
            example = "Validation error"
    )
    private String message;

    @Schema(
            description = "Request path where the error occurred",
            example = "/books"
    )
    private String path;

    public StandardError(){

    }

    public StandardError(Instant timestamp, Integer status, String error, String message, String path) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }
}
