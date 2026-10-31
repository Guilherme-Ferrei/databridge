package com.databridge.repository;
import com.databridge.domain.MigrationPlan;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface MigrationPlanRepository extends JpaRepository<MigrationPlan, UUID> { List<MigrationPlan> findAllByOwnerIdOrderByCreatedAtDesc(UUID ownerId); Optional<MigrationPlan> findByIdAndOwnerId(UUID id, UUID ownerId); }

