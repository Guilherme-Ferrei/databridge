package com.databridge.connector;
import com.databridge.domain.DatabaseConnection;
public record ConnectionDescriptor(DatabaseConnection.Engine engine, DatabaseConnection.Purpose purpose, String host, Integer port,
        String databaseName, String username, String password, boolean sslEnabled) {}

