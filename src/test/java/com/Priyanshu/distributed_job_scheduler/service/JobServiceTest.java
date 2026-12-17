package com.Priyanshu.distributed_job_scheduler.service;

import com.Priyanshu.distributed_job_scheduler.api.dto.JobResponse;
import com.Priyanshu.distributed_job_scheduler.api.dto.SubmitJobRequest;
import com.Priyanshu.distributed_job_scheduler.domain.JobStatus;
import com.Priyanshu.distributed_job_scheduler.domain.JobType;
import com.Priyanshu.distributed_job_scheduler.repository.JobRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class JobServiceTest {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    @Autowired
    private JobService jobService;

    @Autowired
    private JobRepository jobRepository;

    private SubmitJobRequest request(OffsetDateTime scheduledAt, Integer maxRetries) {
        return new SubmitJobRequest(
                "  GenerateDailyReport  ",
                JobType.REPORT,
                MAPPER.readTree("{\"reportType\":\"SALES\"}"),
                scheduledAt,
                maxRetries);
    }

    @Test
    void submitSavesJobAsScheduled() {
        JobResponse response = jobService.submit(
                request(OffsetDateTime.parse("2030-01-01T00:00:00Z"), 5));

        assertThat(response.id()).isNotNull();
        assertThat(response.status()).isEqualTo(JobStatus.SCHEDULED);
        assertThat(response.jobName()).isEqualTo("GenerateDailyReport");   // trimmed
        assertThat(response.maxRetries()).isEqualTo(5);
        assertThat(response.attemptCount()).isZero();
        assertThat(response.payload().get("reportType").asString()).isEqualTo("SALES");
        assertThat(jobRepository.findById(response.id())).isPresent();
    }

    @Test
    void maxRetriesDefaultsToThree() {
        JobResponse response = jobService.submit(
                request(OffsetDateTime.parse("2030-01-01T00:00:00Z"), null));

        assertThat(response.maxRetries()).isEqualTo(3);
    }

    @Test
    void offsetTimeIsStoredAsUtc() {
        JobResponse response = jobService.submit(
                request(OffsetDateTime.parse("2030-01-01T05:30:00+05:30"), 3));

        assertThat(response.scheduledAt()).isEqualTo(Instant.parse("2030-01-01T00:00:00Z"));
    }

    @Test
    void timeInThePastIsRejected() {
        OffsetDateTime past = OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(10);

        assertThatThrownBy(() -> jobService.submit(request(past, 3)))
                .isInstanceOf(InvalidJobRequestException.class)
                .hasMessageContaining("past");
        assertThat(jobRepository.count()).isZero();
    }

    @Test
    void timeOneSecondAgoIsAcceptedBecauseOfTolerance() {
        OffsetDateTime justNow = OffsetDateTime.now(ZoneOffset.UTC).minusSeconds(1);

        JobResponse response = jobService.submit(request(justNow, 3));

        assertThat(response.status()).isEqualTo(JobStatus.SCHEDULED);
    }
}