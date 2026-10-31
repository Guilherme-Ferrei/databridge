package com.databridge.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import lombok.*;

@Entity @Table(name = "database_connections") @Getter @Setter @NoArgsConstructor
public class DatabaseConnection {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "owner_id") private UserAccount owner;
    @Column(nullable = false, length = 120) private String name;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private Engine engine;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private Purpose purpose;
    @Column(length = 255) private String host;
    private Integer port;
    @Column(name = "database_name", nullable = false, length = 500) private String databaseName;
    @Column(name = "username_encrypted", length = 1000) private String usernameEncrypted;
    @Column(name = "password_encrypted", length = 1000) private String passwordEncrypted;
    @Column(name = "ssl_enabled", nullable = false) private boolean sslEnabled;
    @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false) private Instant updatedAt = Instant.now();
    @Version private long version;
    public enum Engine { POSTGRESQL, MYSQL, SQLITE }
    public enum Purpose { SOURCE, DESTINATION }
}

