package cz.cvut.fel.nss.libraflow.common.dto;

import cz.cvut.fel.nss.libraflow.common.model.Role;

/**
 * DTO pro výstup uživatelských dat přes REST.
 *
 * <p>Pozor: <b>neobsahuje password</b> (na rozdíl od interní User entity v UserService).
 * Tento DTO je veřejný kontrakt – posílá se z UserService klientovi
 * a používají ho další služby (např. Auth Server při validaci credentials).</p>
 */
public class UserDto {

    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private Role role;

    public UserDto() {}

    public UserDto(Long id, String username, String email,
                   String firstName, String lastName, Role role) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}