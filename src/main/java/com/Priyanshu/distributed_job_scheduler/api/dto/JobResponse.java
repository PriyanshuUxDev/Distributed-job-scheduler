package com.Priyanshu.distributed_job_scheduler.api.dto;

import com.Priyanshu.distributed_job_scheduler.domain.JobStatus;
import com.Priyanshu.distributed_job_scheduler.domain.JobType;
import tools.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.UUID;

public record JobResponse(
        UUID id,
        String jobName,
        JobType jobType,
        JsonNode payload,
        JobStatus status,
        Instant scheduledAt,
        int maxRetries,
        int attemptCount,
        Instant nextAttemptAt,
        String lastError,
        Instant createdAt,
        Instant updatedAt
) {
}