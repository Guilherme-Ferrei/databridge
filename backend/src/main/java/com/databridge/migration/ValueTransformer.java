package com.databridge.migration;

import com.databridge.migration.MigrationSpec.*;
import java.math.*;
import java.nio.charset.StandardCharsets;
import java.sql.Types;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class ValueTransformer {
    private static final Set<String> TYPES=Set.of("VARCHAR","TEXT","INTEGER","BIGINT","NUMERIC","DECIMAL","FLOAT","DOUBLE PRECISION","BOOLEAN","DATE","TIME","TIMESTAMP","TIMESTAMPTZ","UUID","JSONB","BYTEA");
    public Object transform(Object value,ColumnRule rule){Object result=value==null?rule.defaultValue():value;for(TransformRule t:rule.transforms())result=apply(result,t);if(result==null&&!rule.nullable())throw new TransformationException("NULL_NOT_ALLOWED","Null is not allowed for "+rule.destinationColumn());return convert(result,rule.destinationType());}
    private Object apply(Object value,TransformRule rule){
        if(value==null)return rule.type()==Transform.DEFAULT_IF_NULL?rule.argument():null;String s=String.valueOf(value);
        return switch(rule.type()){
            case TRIM->s.trim();case UPPERCASE->s.toUpperCase(Locale.ROOT);case LOWERCASE->s.toLowerCase(Locale.ROOT);
            case REPLACE->s.replace(Objects.requireNonNullElse(rule.argument(),""),Objects.requireNonNullElse(rule.secondaryArgument(),""));
            case CONCAT->s+Objects.requireNonNullElse(rule.argument(),"");
            case SPLIT->{String sep=Objects.requireNonNullElse(rule.argument(),",");int idx=Integer.parseInt(Objects.requireNonNullElse(rule.secondaryArgument(),"0"));String[] p=s.split(java.util.regex.Pattern.quote(sep),-1);yield idx>=0&&idx<p.length?p[idx]:null;}
            case DATE_FORMAT->{DateTimeFormatter input=DateTimeFormatter.ofPattern(rule.argument());DateTimeFormatter output=DateTimeFormatter.ofPattern(rule.secondaryArgument());yield LocalDate.parse(s,input).format(output);}
            case BOOLEAN_NORMALIZE->normalizeBoolean(s);
            case NUMBER_NORMALIZE->new BigDecimal(s.replace(Objects.requireNonNullElse(rule.argument(),","),".").replaceAll("[^0-9.\\-]",""));
            case DEFAULT_IF_NULL->value;
        };}
    public Object convert(Object value,String targetType){if(value==null)return null;String type=canonical(targetType);try{return switch(type){
        case "VARCHAR","TEXT"->String.valueOf(value);case "INTEGER"->value instanceof Number n?n.intValue():Integer.valueOf(value.toString());
        case "BIGINT"->value instanceof Number n?n.longValue():Long.valueOf(value.toString());
        case "NUMERIC","DECIMAL"->value instanceof BigDecimal b?b:new BigDecimal(value.toString());case "FLOAT","DOUBLE PRECISION"->value instanceof Number n?n.doubleValue():Double.valueOf(value.toString());
        case "BOOLEAN"->value instanceof Boolean b?b:normalizeBoolean(value.toString());case "DATE"->value instanceof LocalDate d?d:LocalDate.parse(value.toString());
        case "TIME"->value instanceof LocalTime t?t:LocalTime.parse(value.toString());case "TIMESTAMP"->value instanceof LocalDateTime d?d:LocalDateTime.parse(value.toString().replace(' ','T'));
        case "TIMESTAMPTZ"->value instanceof OffsetDateTime d?d:OffsetDateTime.parse(value.toString());case "UUID"->value instanceof UUID u?u:UUID.fromString(value.toString());
        case "JSONB"->value.toString();case "BYTEA"->value instanceof byte[] b?b:value.toString().getBytes(StandardCharsets.UTF_8);default->throw new IllegalArgumentException("Unsupported destination type: "+targetType);
    };}catch(RuntimeException e){throw new TransformationException("INVALID_CONVERSION","Cannot convert value to "+type,e);}}
    public String canonical(String type){String t=Objects.requireNonNull(type,"Destination type is required").trim().toUpperCase(Locale.ROOT).replaceAll("\\s+"," ");if(t.startsWith("VARCHAR("))t="VARCHAR";if(t.startsWith("NUMERIC("))t="NUMERIC";if(!TYPES.contains(t))throw new IllegalArgumentException("Unsupported destination type: "+type);return t;}
    public int jdbcType(String type){return switch(canonical(type)){case"INTEGER"->Types.INTEGER;case"BIGINT"->Types.BIGINT;case"NUMERIC","DECIMAL"->Types.DECIMAL;case"FLOAT","DOUBLE PRECISION"->Types.DOUBLE;case"BOOLEAN"->Types.BOOLEAN;case"DATE"->Types.DATE;case"TIME"->Types.TIME;case"TIMESTAMP"->Types.TIMESTAMP;case"TIMESTAMPTZ"->Types.TIMESTAMP_WITH_TIMEZONE;case"BYTEA"->Types.BINARY;default->Types.VARCHAR;};}
    private static boolean normalizeBoolean(String value){return switch(value.trim().toLowerCase(Locale.ROOT)){case"true","1","yes","y","sim","s","on"->true;case"false","0","no","n","nao","não","off"->false;default->throw new TransformationException("INVALID_BOOLEAN","Unrecognized boolean value");};}
    public static class TransformationException extends RuntimeException{private final String code;public TransformationException(String c,String m){super(m);code=c;}public TransformationException(String c,String m,Throwable t){super(m,t);code=c;}public String code(){return code;}}
}

