package fr.epsi.donjonmarchand.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "utilisateur") // "user" est un mot réservé dans plusieurs SGBD
public class Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String password; // toujours hashé, jamais en clair

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    protected Utilisateur() {}

    public Utilisateur(String username, String password, Role role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }
}