package dev.varsha.quote.support;

import com.jayway.jsonpath.JsonPath;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Base class for integration tests: full Spring context, MockMvc and a real PostgreSQL.
 *
 * <p>By default PostgreSQL runs in Testcontainers. If the environment variable
 * {@code TEST_DATABASE_URL} is set, that database is used instead (for machines where Docker
 * cannot pull images). It is still PostgreSQL, never an in memory database.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(IntegrationTest.TestClockConfig.class)
public abstract class IntegrationTest {

    protected static final Instant NOW = Instant.parse("2026-12-01T09:00:00Z");

    private static PostgreSQLContainer<?> postgres;

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected MutableClock clock;

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String externalUrl = System.getenv("TEST_DATABASE_URL");
        if (externalUrl != null && !externalUrl.isBlank()) {
            registry.add("spring.datasource.url", () -> externalUrl);
            registry.add("spring.datasource.username", () -> envOrDefault("TEST_DATABASE_USERNAME", "postgres"));
            registry.add("spring.datasource.password", () -> envOrDefault("TEST_DATABASE_PASSWORD", "postgres"));
            return;
        }
        if (postgres == null) {
            postgres = new PostgreSQLContainer<>("postgres:16-alpine");
            postgres.start();
        }
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @BeforeEach
    void resetState() {
        clock.setInstant(NOW);
        List<String> tables = jdbcTemplate.queryForList(
                "select tablename from pg_tables where schemaname = 'public' and tablename <> 'flyway_schema_history'",
                String.class);
        if (!tables.isEmpty()) {
            jdbcTemplate.execute("truncate table " + String.join(", ", tables) + " cascade");
        }
    }

    /** Creates a valid quote through the API and returns its id. */
    protected String createQuote() throws Exception {
        String body = mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(QuoteRequests.validQuote()))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    /** Creates a quote and accepts it. */
    protected String createAcceptedQuote() throws Exception {
        String quoteId = createQuote();
        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/quotes/{id}/accept", quoteId));
        return quoteId;
    }

    /** Creates a quote, accepts it and pays with an approved token. */
    protected String createPaidQuote() throws Exception {
        String quoteId = createAcceptedQuote();
        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/quotes/{id}/payments", quoteId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"paymentToken\": \"tok_visa_ok\"}"));
        return quoteId;
    }

    private static String envOrDefault(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }

    @TestConfiguration
    static class TestClockConfig {

        @Bean
        @Primary
        MutableClock testClock() {
            return new MutableClock(NOW);
        }
    }
}
