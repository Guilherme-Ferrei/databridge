package com.databridge.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import lombok.*;

@Entity @Table(name = "migration_runs") @Getter @Setter @NoArgsConstructor
public class MigrationRun {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @ManyToOne(optional = false) @JoinColumn(name = "plan_id") private MigrationPlan plan;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30) private Status status = Status.QUEUED;
    @Column(name = "processed_records", nullable = false) private long processedRecords;
    @Column(name = "rejected_records", nullable = false) private long rejectedRecords;
    @Column(name = "checkpoint_offset", nullable = false) private long checkpointOffset;
    @Column(name = "checkpoint_table", nullable = false) private int checkpointTable;
    @Column(name = "total_records", nullable = false) private long totalRecords;
    @Column(name = "started_at") private Instant startedAt;
    @Column(name = "finished_at") private Instant finishedAt;
    @Column(name = "error_summary", length = 2000) private String errorSummary;
    @Column(name = "validation_json", columnDefinition = "text") private String validationJson;
    @Column(name = "cancel_requested", nullable = false) private boolean cancelRequested;
    @Version private long version;
    public enum Status { QUEUED, RUNNING, COMPLETED, COMPLETED_WITH_ERRORS, FAILED, CANCELLED }
}

