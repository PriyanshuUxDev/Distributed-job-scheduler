package com.Priyanshu.distributed_job_scheduler.repository;

import com.Priyanshu.distributed_job_scheduler.domain.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface JobRepository extends JpaRepository<Job,UUID> {
}
