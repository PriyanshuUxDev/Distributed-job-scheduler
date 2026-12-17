package com.Priyanshu.distributed_job_scheduler.service;

import com.Priyanshu.distributed_job_scheduler.api.dto.JobResponse;
import com.Priyanshu.distributed_job_scheduler.domain.Job;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class JobMapper {

    private final ObjectMapper objectMapper;

    public JobMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public JobResponse toResponse(Job job) {
        JsonNode payload = objectMapper.readTree(job.getPayload());
        return new JobResponse(
                job.getId(),
                job.getJobName(),
                job.getJobType(),
                payload,
                job.getStatus(),
                job.getScheduledAt(),
                job.getMaxRetries(),
                job.getAttemptCount(),
                job.getNextAttemptAt(),
                job.getLastError(),
                job.getCreatedAt(),
                job.getUpdatedAt()
        );
    }
}