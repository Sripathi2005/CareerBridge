package com.careerbridge.testutil;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MysqlScriptExecutorTest {

    @Test
    void parsesDelimiterBlocksForProceduresAndTriggers() {
        String script = """
                -- comment
                DROP PROCEDURE IF EXISTS demo;
                DELIMITER $$
                CREATE PROCEDURE demo()
                BEGIN
                    SELECT 1;
                END $$
                DELIMITER ;
                SELECT 2;
                """;
        List<String> statements = MysqlScriptExecutor.parseStatements(script);
        assertThat(statements).hasSize(3);
        assertThat(statements.get(0)).startsWith("DROP PROCEDURE");
        assertThat(statements.get(1)).contains("CREATE PROCEDURE demo()").contains("END");
        assertThat(statements.get(2)).isEqualTo("SELECT 2");
    }
}
