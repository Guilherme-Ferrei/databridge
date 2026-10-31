package com.databridge.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
import lombok.*;

@Entity @Table(name = "migration_plans") @Getter @Setter @NoArgsConstructor
public class MigrationPlan {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "owner_id") private UserAccount owner;
    @ManyToOne(optional = false) @JoinColumn(name = "source_connection_id") private DatabaseConnection source;
    @ManyToOne(optional = false) @JoinColumn(name = "destination_connection_id") private DatabaseConnection destination;
    @Column(nullable = false, length = 160) private String name;
    @Column(name = "mapping_json", nullable = false, columnDefinition = "text") private String mappingJson;
    @Enumerated(EnumType.STRING) @Column(name = "duplicate_policy", nullable = false, length = 20) private DuplicatePolicy duplicatePolicy = DuplicatePolicy.FAIL;
    @Column(name = "batch_size", nullable = false) private int batchSize = 500;
    @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false) private Instant updatedAt = Instant.now();
    @Version private long version;
    public enum DuplicatePolicy { FAIL, SKIP, UPSERT }
}

