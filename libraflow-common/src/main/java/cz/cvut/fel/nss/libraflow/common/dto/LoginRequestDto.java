package cz.cvut.fel.nss.libraflow.common.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO pro vstup login požadavku.
 *
 * <p>Validace probíhá automaticky díky @Valid v controlleru –
 * Spring vrátí 400 Bad Request pokud chybí username nebo password.</p>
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