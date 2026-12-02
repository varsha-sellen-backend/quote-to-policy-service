package dev.varsha.quote.policy;

import java.time.LocalDate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** POL-&lt;year&gt;-&lt;6 digit sequence&gt;. A database sequence keeps numbers unique across instances. */
@Component
public class PolicyNumberGenerator {

    private final JdbcTemplate jdbcTemplate;

    public PolicyNumberGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String next(LocalDate issueDate) {
        Long sequence = jdbcTemplate.queryForObject("select nextval('policy_number_seq')", Long.class);
        return "POL-%d-%06d".formatted(issueDate.getYear(), sequence);
    }
}
