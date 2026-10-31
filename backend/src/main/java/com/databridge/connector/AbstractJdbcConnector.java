package com.databridge.connector;

import com.databridge.connector.SchemaModels.*;
import com.databridge.domain.DatabaseConnection;
import java.sql.*;
import java.util.*;
import org.springframework.jdbc.support.JdbcUtils;

public abstract class AbstractJdbcConnector implements DatabaseConnector {
    protected abstract String jdbcUrl(ConnectionDescriptor d);
    @Override public Connection open(ConnectionDescriptor d) throws Exception {
        var props = new Properties();
        if (d.username()!=null) props.setProperty("user", d.username());
        if (d.password()!=null) props.setProperty("password", d.password());
        props.setProperty("connectTimeout", "5"); props.setProperty("socketTimeout", "30");
        Connection c = DriverManager.getConnection(jdbcUrl(d), props);
        if (d.purpose()== DatabaseConnection.Purpose.SOURCE) { try { c.setReadOnly(true); } catch (SQLException ignored) {} }
        return c;
    }
    @Override public DatabaseSchema inspect(ConnectionDescriptor d) {
        try (Connection c=open(d)) {
            var meta=c.getMetaData(); var bySchema=new TreeMap<String,List<TableInfo>>();
            try (ResultSet tables=meta.getTables(c.getCatalog(), null, "%", new String[]{"TABLE","VIEW"})) {
                while(tables.next()) {
                    String schema=Objects.requireNonNullElse(tables.getString("TABLE_SCHEM"), "main");
                    String name=tables.getString("TABLE_NAME");
                    if (isSystem(schema,name)) continue;
                    bySchema.computeIfAbsent(schema,k->new ArrayList<>()).add(describeTable(c,meta,schema,name,tables.getString("TABLE_TYPE")));
                }
            }
            return new DatabaseSchema(bySchema.entrySet().stream().map(e->new SchemaInfo(e.getKey(),e.getValue())).toList());
        } catch(Exception e){ throw new IllegalArgumentException("Unable to read schema: "+safe(e)); }
    }
    protected boolean isSystem(String schema,String table){ return schema.matches("(?i)(pg_catalog|information_schema|mysql|performance_schema|sys)") || table.startsWith("sqlite_"); }
    private TableInfo describeTable(Connection c, DatabaseMetaData meta,String schema,String table,String type) throws SQLException {
        var columns=new ArrayList<ColumnInfo>();
        try(var rs=meta.getColumns(c.getCatalog(), schema.equals("main")?null:schema, table, "%")){ while(rs.next()) columns.add(new ColumnInfo(rs.getString("COLUMN_NAME"),rs.getString("TYPE_NAME"),rs.getInt("DATA_TYPE"),nullableInt(rs,"COLUMN_SIZE"),nullableInt(rs,"DECIMAL_DIGITS"),rs.getInt("NULLABLE")!=DatabaseMetaData.columnNoNulls,rs.getString("COLUMN_DEF"),rs.getInt("ORDINAL_POSITION"))); }
        var pk=new ArrayList<Map.Entry<Short,String>>(); try(var rs=meta.getPrimaryKeys(c.getCatalog(),schema.equals("main")?null:schema,table)){ while(rs.next()) pk.add(Map.entry(rs.getShort("KEY_SEQ"),rs.getString("COLUMN_NAME"))); }
        var fks=new ArrayList<ForeignKeyInfo>(); try(var rs=meta.getImportedKeys(c.getCatalog(),schema.equals("main")?null:schema,table)){ while(rs.next()) fks.add(new ForeignKeyInfo(rs.getString("FK_NAME"),rs.getString("FKCOLUMN_NAME"),rs.getString("PKTABLE_SCHEM"),rs.getString("PKTABLE_NAME"),rs.getString("PKCOLUMN_NAME"))); }
        var indexMap=new LinkedHashMap<String,MutableIndex>(); try(var rs=meta.getIndexInfo(c.getCatalog(),schema.equals("main")?null:schema,table,false,false)){ while(rs.next()){ String n=rs.getString("INDEX_NAME"),col=rs.getString("COLUMN_NAME"); if(n!=null&&col!=null) indexMap.computeIfAbsent(n,k->new MutableIndex(!getBoolean(rs,"NON_UNIQUE"))).columns.add(col); } }
        long rows=-1; try { rows=countOpen(c,schema,table); } catch(Exception ignored) {}
        return new TableInfo(schema,table,type,rows,columns,pk.stream().sorted(Map.Entry.comparingByKey()).map(Map.Entry::getValue).toList(),fks,indexMap.entrySet().stream().map(e->new IndexInfo(e.getKey(),e.getValue().unique,e.getValue().columns)).toList());
    }
    @Override public Page preview(ConnectionDescriptor d,String schema,String table,int page,int size){ int safeSize=Math.min(Math.max(size,1),100); long offset=(long)Math.max(page,0)*safeSize; Batch b=readBatch(d,schema,table,offset,safeSize+1); var rows=b.rows(); boolean next=rows.size()>safeSize; return new Page(next?rows.subList(0,safeSize):rows,page,safeSize,next); }
    @Override public Batch readBatch(ConnectionDescriptor d,String schema,String table,long offset,int size){
        try(Connection c=open(d)){ String quote=c.getMetaData().getIdentifierQuoteString(); String qualified=qualified(schema,table,quote); String sql="SELECT * FROM "+qualified+" LIMIT ? OFFSET ?"; var rows=new ArrayList<Map<String,Object>>(); var cols=new ArrayList<String>();
            try(PreparedStatement ps=c.prepareStatement(sql)){ ps.setInt(1,size); ps.setLong(2,offset); ps.setQueryTimeout(30); try(ResultSet rs=ps.executeQuery()){ var md=rs.getMetaData(); for(int i=1;i<=md.getColumnCount();i++) cols.add(md.getColumnLabel(i)); while(rs.next()){ var row=new LinkedHashMap<String,Object>(); for(int i=1;i<=cols.size();i++) row.put(cols.get(i-1),JdbcUtils.getResultSetValue(rs,i)); rows.add(row); } } }
            return new Batch(cols,rows,offset,rows.size()==size);
        } catch(Exception e){ throw new IllegalArgumentException("Unable to read table: "+safe(e)); }
    }
    @Override public long count(ConnectionDescriptor d,String schema,String table){ try(Connection c=open(d)){return countOpen(c,schema,table);}catch(Exception e){throw new IllegalArgumentException("Unable to count table: "+safe(e));} }
    private long countOpen(Connection c,String schema,String table)throws SQLException{ try(Statement s=c.createStatement()){s.setQueryTimeout(30);try(ResultSet rs=s.executeQuery("SELECT COUNT(*) FROM "+qualified(schema,table,c.getMetaData().getIdentifierQuoteString()))){rs.next();return rs.getLong(1);}} }
    protected String qualified(String schema,String table,String quote){ String t=SqlIdentifier.quote(table,quote); return schema==null||schema.isBlank()||schema.equals("main")?t:SqlIdentifier.quote(schema,quote)+"."+t; }
    private static Integer nullableInt(ResultSet r,String n)throws SQLException{int v=r.getInt(n);return r.wasNull()?null:v;} private static boolean getBoolean(ResultSet r,String n){try{return r.getBoolean(n);}catch(SQLException e){return false;}}
    protected static String safe(Exception e){String m=e.getMessage();return m==null?e.getClass().getSimpleName():m.replaceAll("(?i)(password|pwd)=[^;&\\s]+","$1=***");}
    private static class MutableIndex{final boolean unique;final List<String> columns=new ArrayList<>();MutableIndex(boolean u){unique=u;}}
}

