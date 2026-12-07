package com.Priyanshu.distributed_job_scheduler.repository;

import com.Priyanshu.distributed_job_scheduler.domain.Job;
import com.Priyanshu.distributed_job_scheduler.domain.JobStatus;
import com.Priyanshu.distributed_job_scheduler.domain.JobType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional   // each test is rolled back, so the jobs table stays clean
class JobRepositoryTest {

    @Autowired
    private JobRepository jobRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private Job newJob() {
        return new Job(
                "GenerateDailyReport",
                JobType.REPORT,
                "{\"reportType\":\"SALES\"}",
                Instant.parse("2026-12-10T00:00:00Z"),
                3);
    }

    @Test
    void savesJobAndReadsItBack() {
        Job saved = jobRepository.saveAndFlush(newJob());
        entityManager.clear();   // forget the object so the next read really hits MySQL

        Job found = jobRepository.findById(saved.getId()).orElseThrow();

        assertThat(found.getJobName()).isEqualTo("GenerateDailyReport");
        assertThat(found.getJobType()).isEqualTo(JobType.REPORT);
        assertThat(found.getStatus()).isEqualTo(JobStatus.SCHEDULED);
        assertThat(found.getScheduledAt()).isEqualTo(Instant.parse("2026-12-10T00:00:00Z"));
        assertThat(found.getMaxRetries()).isEqualTo(3);
        assertThat(found.getAttemptCount()).isZero();
        assertThat(found.getNextAttemptAt()).isNull();
        assertThat(found.getPayload()).contains("SALES");
        assertThat(found.getCreatedAt()).isNotNull();
        assertThat(found.getUpdatedAt()).isNotNull();
        assertThat(found.getVersion()).isZero();
    }

    @Test
    void storesIdAsReadableUuidText() {
        Job saved = jobRepository.saveAndFlush(newJob());

        Object stored = entityManager
                .createNativeQuery("select id from jobs where id = ?1")
                .setParameter(1, saved.getId().toString())
                .getSingleResult();

        assertThat(stored).isEqualTo(saved.getId().toString());
    }

    @Test
    void unknownIdReturnsEmpty() {
        assertThat(jobRepository.findById(UUID.randomUUID())).isEmpty();
    }
}