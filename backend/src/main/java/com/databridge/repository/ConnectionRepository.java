package com.databridge.repository;
import com.databridge.domain.DatabaseConnection;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ConnectionRepository extends JpaRepository<DatabaseConnection, UUID> { List<DatabaseConnection> findAllByOwnerIdOrderByCreatedAtDesc(UUID ownerId); Optional<DatabaseConnection> findByIdAndOwnerId(UUID id, UUID ownerId); }

