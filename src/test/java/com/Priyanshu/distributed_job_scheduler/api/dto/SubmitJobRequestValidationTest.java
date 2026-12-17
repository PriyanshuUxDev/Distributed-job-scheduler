package com.Priyanshu.distributed_job_scheduler.api.dto;

import com.Priyanshu.distributed_job_scheduler.domain.JobType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.OffsetDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class SubmitJobRequestValidationTest {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private JsonNode json(String text) {
        return MAPPER.readTree(text);
    }

    private SubmitJobRequest valid() {
        return new SubmitJobRequest(
                "GenerateDailyReport",
                JobType.REPORT,
                json("{\"reportType\":\"SALES\"}"),
                OffsetDateTime.parse("2030-01-01T00:00:00Z"),
                3);
    }

    private Set<String> violatedFields(SubmitJobRequest request) {
        Set<ConstraintViolation<SubmitJobRequest>> violations = validator.validate(request);
        return violations.stream()
                .map(v -> v.getPropertyPath().toString())
                .collect(java.util.stream.Collectors.toSet());
    }

    @Test
    void validRequestHasNoViolations() {
        assertThat(validator.validate(valid())).isEmpty();
    }

    @Test
    void maxRetriesIsOptional() {
        SubmitJobRequest r = new SubmitJobRequest("A", JobType.REPORT,
                json("{}"), OffsetDateTime.parse("2030-01-01T00:00:00Z"), null);
        assertThat(validator.validate(r)).isEmpty();
    }

    @Test
    void blankJobNameIsRejected() {
        SubmitJobRequest r = new SubmitJobRequest("  ", JobType.REPORT,
                json("{}"), OffsetDateTime.parse("2030-01-01T00:00:00Z"), 3);
        assertThat(violatedFields(r)).contains("jobName");
    }

    @Test
    void tooLongJobNameIsRejected() {
        SubmitJobRequest r = new SubmitJobRequest("x".repeat(101), JobType.REPORT,
                json("{}"), OffsetDateTime.parse("2030-01-01T00:00:00Z"), 3);
        assertThat(violatedFields(r)).contains("jobName");
    }

    @Test
    void missingJobTypeScheduledAtAndPayloadAreRejected() {
        SubmitJobRequest r = new SubmitJobRequest("A", null, null, null, 3);
        assertThat(violatedFields(r)).contains("jobType", "payload", "scheduledAt");
    }

    @Test
    void payloadMustBeAJsonObject() {
        SubmitJobRequest array = new SubmitJobRequest("A", JobType.REPORT,
                json("[1,2,3]"), OffsetDateTime.parse("2030-01-01T00:00:00Z"), 3);
        SubmitJobRequest text = new SubmitJobRequest("A", JobType.REPORT,
                json("\"hello\""), OffsetDateTime.parse("2030-01-01T00:00:00Z"), 3);

        assertThat(violatedFields(array)).contains("payloadAnObject");
        assertThat(violatedFields(text)).contains("payloadAnObject");
    }

    @Test
    void maxRetriesMustBeBetweenZeroAndTen() {
        SubmitJobRequest tooHigh = new SubmitJobRequest("A", JobType.REPORT,
                json("{}"), OffsetDateTime.parse("2030-01-01T00:00:00Z"), 11);
        SubmitJobRequest negative = new SubmitJobRequest("A", JobType.REPORT,
                json("{}"), OffsetDateTime.parse("2030-01-01T00:00:00Z"), -1);

        assertThat(violatedFields(tooHigh)).contains("maxRetries");
        assertThat(violatedFields(negative)).contains("maxRetries");
    }
}