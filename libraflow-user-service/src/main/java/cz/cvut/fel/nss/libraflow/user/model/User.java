package cz.cvut.fel.nss.libraflow.user.model;

import cz.cvut.fel.nss.libraflow.common.model.Role;
import jakarta.persistence.*;

/**
 * JPA entita reprezentující uživatele systému LibraFlow.
 *
 * <p>Doménový kontext: tato entita je <b>interní</b> pro UserService.
 * Žádná jiná mikroslužba ji nevidí přímo – komunikace ven probíhá
 * pouze přes UserDto (REST API) nebo UserRegistered event (Kafka).</p>
 *
 * <p>Constraints:</p>
 * <ul>
 *   <li>username – unikátní, používá se pro login</li>
 *   <li>email – unikátní, používá se pro notifikace</li>
 *   <li>password – BCrypt hash, nikdy plain text</li>
 *   <li>role – ROLE_MEMBER (default) nebo ROLE_ADMIN</li>
 * </ul>
 */
@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(name = "uk_users_username", columnNames = "username"),
        @UniqueConstraint(name = "uk_users_email", columnNames = "email")
})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String username;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(nullable = false, length = 100)
    private String password;

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.ROLE_MEMBER;

    public User() {
        // JPA requires no-args constructor
    }

    public User(String username, String email, String password,
                String firstName, String lastName, Role role) {
        this.username = username;
        this.email = email;
        this.password = password;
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

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}