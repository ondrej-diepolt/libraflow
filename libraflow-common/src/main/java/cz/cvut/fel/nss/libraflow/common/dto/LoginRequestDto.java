package cz.cvut.fel.nss.libraflow.common.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO for the login request input.
 *
 * <p>Validation runs automatically thanks to @Valid in the controller -
 * Spring returns 400 Bad Request if username or password is missing.</p>
 */
public class LoginRequestDto {

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;

    public LoginRequestDto() {}

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}