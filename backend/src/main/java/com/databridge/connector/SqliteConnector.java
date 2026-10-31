package com.databridge.connector;
import com.databridge.config.DataBridgeProperties;
import com.databridge.domain.DatabaseConnection;
import java.nio.file.*;
import org.springframework.stereotype.Component;
@Component public class SqliteConnector extends AbstractJdbcConnector {
    private final Path root;
    public SqliteConnector(DataBridgeProperties p){root=Path.of(p.sqliteRoot()).toAbsolutePath().normalize();}
    public boolean supports(DatabaseConnection.Engine e){return e==DatabaseConnection.Engine.SQLITE;}
    protected String jdbcUrl(ConnectionDescriptor d){Path path=Path.of(d.databaseName()).toAbsolutePath().normalize();if(!path.startsWith(root))throw new IllegalArgumentException("SQLite file must be inside configured demo directory");if(!Files.isRegularFile(path))throw new IllegalArgumentException("SQLite file does not exist");return "jdbc:sqlite:file:"+path.toString().replace('\\','/')+"?mode=ro";}
}

