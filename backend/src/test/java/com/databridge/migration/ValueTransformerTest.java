package com.databridge.migration;

import static org.junit.jupiter.api.Assertions.*;
import com.databridge.migration.MigrationSpec.*;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.*;

class ValueTransformerTest {
    private final ValueTransformer transformer=new ValueTransformer();
    @Test void appliesWhitelistedTransformations(){var rule=new ColumnRule("name","name","TEXT",false,null,List.of(new TransformRule(Transform.TRIM,null,null),new TransformRule(Transform.UPPERCASE,null,null)),false);assertEquals("MARIA",transformer.transform("  maria ",rule));}
    @Test void convertsNumbersAndLocalizedBooleans(){assertEquals(new BigDecimal("19.90"),transformer.convert("19.90","NUMERIC"));assertEquals(true,transformer.convert("sim","BOOLEAN"));}
    @Test void neverSilentlyDropsInvalidValue(){var error=assertThrows(ValueTransformer.TransformationException.class,()->transformer.convert("not-a-date","DATE"));assertEquals("INVALID_CONVERSION",error.code());}
    @Test void blocksArbitraryDatabaseTypes(){assertThrows(IllegalArgumentException.class,()->transformer.canonical("TEXT); DROP TABLE users; --"));}
}

