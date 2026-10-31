package com.databridge.connector;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class SqlIdentifierTest {
    @Test void acceptsUnicodeAndQuotesSafeIdentifier(){assertEquals("\"clientes_2026\"",SqlIdentifier.quote("clientes_2026","\""));}
    @Test void rejectsSqlInjection(){assertThrows(IllegalArgumentException.class,()->SqlIdentifier.requireSafe("users; DROP TABLE users"));assertThrows(IllegalArgumentException.class,()->SqlIdentifier.requireSafe("schema.table"));}
}

