package dev.varsha.quote;

import static org.assertj.core.api.Assertions.assertThat;

import dev.varsha.quote.support.IntegrationTest;
import org.junit.jupiter.api.Test;

class ApplicationStartsTest extends IntegrationTest {

    @Test
    void contextStartsAgainstPostgres() {
        assertThat(mockMvc).isNotNull();
    }
}
