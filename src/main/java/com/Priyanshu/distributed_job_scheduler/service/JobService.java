package com.Priyanshu.distributed_job_scheduler.service;

import com.Priyanshu.distributed_job_scheduler.api.dto.JobResponse;
import com.Priyanshu.distributed_job_scheduler.api.dto.SubmitJobRequest;
import com.Priyanshu.distributed_job_scheduler.domain.Job;
import com.Priyanshu.distributed_job_scheduler.repository.JobRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class JobService {

    private static final Logger log = LoggerFactory.getLogger(JobService.class);

    /** A job scheduled up to 5 seconds in the past is still accepted. */
    private static final Duration PAST_TOLERANCE = Duration.ofSeconds(5);
    private static final int DEFAULT_MAX_RETRIES = 3;

    private final JobRepository jobRepository;
    private final JobMapper jobMapper;
    private final Clock clock;

    public JobService(JobRepository jobRepository, JobMapper jobMapper, Clock clock) {
        this.jobRepository = jobRepository;
        this.jobMapper = jobMapper;
        this.clock = clock;
    }

    @Transactional
    public JobResponse submit(SubmitJobRequest request) {
        // Stored in UTC, trimmed to microseconds because the column is DATETIME(6)
        Instant scheduledAt = request.scheduledAt().toInstant().truncatedTo(ChronoUnit.MICROS);

        Instant now = Instant.now(clock);
        if (scheduledAt.isBefore(now.minus(PAST_TOLERANCE))) {
            throw new InvalidJobRequestException("scheduledAt must not be in the past");
        }

        int maxRetries = request.maxRetries() != null ? request.maxRetries() : DEFAULT_MAX_RETRIES;

        Job job = new Job(
                request.jobName().trim(),
                request.jobType(),
                request.payload().toString(),
                scheduledAt,
                maxRetries
        );

        Job saved = jobRepository.save(job);
        log.info("Job submitted jobId={} type={} scheduledAt={}",
                saved.getId(), saved.getJobType(), saved.getScheduledAt());

        return jobMapper.toResponse(saved);
    }
}