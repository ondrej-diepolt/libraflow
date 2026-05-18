package cz.cvut.fel.nss.libraflow.common.dto;

/**
 * DTO pro výstup login response – obsahuje JWT access token.
 *
 * <p>Formát odpovídá OAuth2 Bearer Token Response (RFC 6749 sekce 5.1).</p>
 *
 * <p>Příklad JSON:</p>
 * <pre>
 * {
 *   "accessToken": "eyJhbGc...",
 *   "tokenType": "Bearer",
 *   "expiresIn": 3600
 * }
 * </pre>
 */
public class JwtTokenDto {

    private String accessToken;
    private String tokenType = "Bearer";
    private long expiresIn;  // v sekundách

    public JwtTokenDto() {}

    public JwtTokenDto(String accessToken, long expiresIn) {
        this.accessToken = accessToken;
        this.expiresIn = expiresIn;
    }

    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }

    public String getTokenType() { return tokenType; }
    public void setTokenType(String tokenType) { this.tokenType = tokenType; }

    public long getExpiresIn() { return expiresIn; }
    public void setExpiresIn(long expiresIn) { this.expiresIn = expiresIn; }
}