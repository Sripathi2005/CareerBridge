package com.careerbridge.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CsvExporterTest {

    @Test
    void escapesCommasQuotesNewlinesAndNulls() {
        String csv = CsvExporter.toCsv(
                new String[]{"Name", "Notes"},
                List.<Object[]>of(
                        new Object[]{"Sharma, Ananya", "Said \"Hello\""},
                        new Object[]{null, "Line1\nLine2"}
                )
        );
        assertThat(csv).isEqualTo(
                "Name,Notes\r\n"
                        + "\"Sharma, Ananya\",\"Said \"\"Hello\"\"\"\r\n"
                        + ",\"Line1\nLine2\"\r\n"
        );
    }
}
