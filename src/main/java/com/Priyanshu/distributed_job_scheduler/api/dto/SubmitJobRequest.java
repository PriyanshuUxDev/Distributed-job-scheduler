package com.Priyanshu.distributed_job_scheduler.api.dto;

import com.Priyanshu.distributed_job_scheduler.domain.JobType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tools.jackson.databind.JsonNode;

import java.time.OffsetDateTime;

public record SubmitJobRequest(

        @NotBlank(message = "jobName is required")
        @Size(max = 100, message = "jobName must be at most 100 characters")
        String jobName,

        @NotNull(message = "jobType is required")
        JobType jobType,

        @NotNull(message = "payload is required")
        JsonNode payload,

        @NotNull(message = "scheduledAt is required")
        OffsetDateTime scheduledAt,

        @Min(value = 0, message = "maxRetries must be at least 0")
        @Max(value = 10, message = "maxRetries must be at most 10")
        Integer maxRetries
) {

    @JsonIgnore
    @AssertTrue(message = "payload must be a JSON object")
    public boolean isPayloadAnObject() {
        return payload == null || payload.isObject();
    }
}