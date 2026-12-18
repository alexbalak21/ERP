package com.erp.platform;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NamesTest {

    @Test
    void codeIsUpperCasedAndTrimmed() {
        assertThat(Names.code(" customer_1 ", "Table")).isEqualTo("CUSTOMER_1");
    }

    @Test
    void invalidCodesAreRejected() {
        for (String bad : new String[]{"", "  ", "1ABC", "A-B", "A B", "A;DROP TABLE X", "É"}) {
            assertThatThrownBy(() -> Names.code(bad, "Table")).isInstanceOf(IllegalArgumentException.class);
        }
        assertThatThrownBy(() -> Names.code(null, "Table")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Names.code("A".repeat(51), "Table")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void physicalNamesAreLowerCaseAndQuoted() {
        assertThat(Names.physical("CUSTOMER")).isEqualTo("\"customer\"");
    }

    @Test
    void snakeToCamel() {
        assertThat(Names.camel("source_table_id")).isEqualTo("sourceTableId");
        assertThat(Names.camel("id")).isEqualTo("id");
    }

    @Test
    void sqlTypeMapping() {
        assertThat(PublishService.sqlType("STRING", 20)).isEqualTo("VARCHAR(20)");
        assertThat(PublishService.sqlType("STRING", null)).isEqualTo("VARCHAR(50)");
        assertThat(PublishService.sqlType("TEXT", null)).isEqualTo("TEXT");
        assertThat(PublishService.sqlType("INTEGER", null)).isEqualTo("BIGINT");
        assertThat(PublishService.sqlType("DECIMAL", null)).isEqualTo("NUMERIC(18,4)");
        assertThat(PublishService.sqlType("BOOLEAN", null)).isEqualTo("BOOLEAN");
        assertThat(PublishService.sqlType("DATE", null)).isEqualTo("DATE");
        assertThat(PublishService.sqlType("DATETIME", null)).isEqualTo("TIMESTAMP");
        assertThatThrownBy(() -> PublishService.sqlType("BLOB", null)).isInstanceOf(IllegalArgumentException.class);
    }
}
