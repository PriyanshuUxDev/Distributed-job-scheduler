package com.Priyanshu.distributed_job_scheduler.domain;

public enum JobStatus {
    SCHEDULED,
    QUEUED,
    RUNNING,
    RETRY_PENDING,
    COMPLETED,
    FAILED,
    CANCELLED;

    /** Returns true only for moves allowed in docs/job-lifecycle.md. */
    public boolean canTransitionTo(JobStatus target) {
        return switch (this) {
            case SCHEDULED -> target == QUEUED || target == CANCELLED;
            case QUEUED -> target == RUNNING || target == CANCELLED;
            case RUNNING -> target == COMPLETED || target == RETRY_PENDING || target == FAILED;
            case RETRY_PENDING -> target == QUEUED;
            case COMPLETED, FAILED, CANCELLED -> false;
        };
    }

    public boolean isFinal() {
        return this == COMPLETED || this == FAILED || this == CANCELLED;
    }
}