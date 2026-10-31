package com.databridge.connector;
import com.databridge.domain.DatabaseConnection;
import org.springframework.stereotype.Component;
@Component public class MySqlConnector extends AbstractJdbcConnector {
    public boolean supports(DatabaseConnection.Engine e){return e==DatabaseConnection.Engine.MYSQL;}
    protected String jdbcUrl(ConnectionDescriptor d){return "jdbc:mysql://"+d.host()+":"+(d.port()==null?3306:d.port())+"/"+d.databaseName()+"?useSSL="+d.sslEnabled()+"&allowPublicKeyRetrieval=false&connectTimeout=5000&socketTimeout=30000&serverTimezone=UTC";}
}

