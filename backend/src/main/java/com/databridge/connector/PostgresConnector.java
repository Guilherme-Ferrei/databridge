package com.databridge.connector;
import com.databridge.domain.DatabaseConnection;
import org.springframework.stereotype.Component;
@Component public class PostgresConnector extends AbstractJdbcConnector {
    public boolean supports(DatabaseConnection.Engine e){return e==DatabaseConnection.Engine.POSTGRESQL;}
    protected String jdbcUrl(ConnectionDescriptor d){return "jdbc:postgresql://"+d.host()+":"+(d.port()==null?5432:d.port())+"/"+d.databaseName()+"?sslmode="+(d.sslEnabled()?"require":"disable")+"&connectTimeout=5&socketTimeout=30";}
}

