package cz.cvut.fel.nss.libraflow.common.rest;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Standardní formát chybové odpovědi pro REST API.
 *
 * <p>Všechny mikroslužby vrací chyby v tomto tvaru – díky tomu má
 * frontend / API klient konzistentní strukturu pro error handling.</p>
 *
 * <p>Příklad JSON:</p>
 * <pre>
 * {
 *   "timestamp": "2026-05-17T10:30:00Z",
 *   "status": 409,
 *   "error": "Conflict",
 *   "message": "Username 'alice' is already taken",
 *   "path": "/api/v1/users/register",
 *   "details": []
 * }
 * </pre>
 */
public class ErrorResponse {

    private Instant timestamp = Instant.now();
    private int status;
    private String error;
    private String message;
    private String path;
    private List<String> details = new ArrayList<>();

    public ErrorResponse() {}

    public ErrorResponse(int status, String error, String message, String path) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public List<String> getDetails() { return details; }
    public void setDetails(List<String> details) { this.details = details; }
}