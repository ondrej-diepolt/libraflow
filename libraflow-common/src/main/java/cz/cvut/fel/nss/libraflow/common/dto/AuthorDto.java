package cz.cvut.fel.nss.libraflow.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO representing a book author. Used both as input (create/update) and as output.
 */
public class AuthorDto {
    private Long id;
    @NotBlank @Size(max = 100) private String firstName;
    @NotBlank @Size(max = 100) private String lastName;

    public AuthorDto() {}

    public AuthorDto(Long id, String firstName, String lastName) {
        this.id = id; this.firstName = firstName; this.lastName = lastName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getFullName() { return firstName + " " + lastName; }
}