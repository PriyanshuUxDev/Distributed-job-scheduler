package com.Priyanshu.distributed_job_scheduler.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JobStatusTest {

    @Test
    void scheduledCanBeQueuedOrCancelledOnly() {
        assertThat(JobStatus.SCHEDULED.canTransitionTo(JobStatus.QUEUED)).isTrue();
        assertThat(JobStatus.SCHEDULED.canTransitionTo(JobStatus.CANCELLED)).isTrue();
        assertThat(JobStatus.SCHEDULED.canTransitionTo(JobStatus.RUNNING)).isFalse();
        assertThat(JobStatus.SCHEDULED.canTransitionTo(JobStatus.COMPLETED)).isFalse();
    }

    @Test
    void runningCannotBeCancelled() {
        assertThat(JobStatus.RUNNING.canTransitionTo(JobStatus.CANCELLED)).isFalse();
        assertThat(JobStatus.RUNNING.canTransitionTo(JobStatus.COMPLETED)).isTrue();
        assertThat(JobStatus.RUNNING.canTransitionTo(JobStatus.RETRY_PENDING)).isTrue();
        assertThat(JobStatus.RUNNING.canTransitionTo(JobStatus.FAILED)).isTrue();
    }

    @Test
    void retryPendingCanOnlyGoBackToQueued() {
        assertThat(JobStatus.RETRY_PENDING.canTransitionTo(JobStatus.QUEUED)).isTrue();
        assertThat(JobStatus.RETRY_PENDING.canTransitionTo(JobStatus.RUNNING)).isFalse();
    }

    @Test
    void finalStatesHaveNoExit() {
        for (JobStatus from : JobStatus.values()) {
            if (from.isFinal()) {
                for (JobStatus to : JobStatus.values()) {
                    assertThat(from.canTransitionTo(to))
                            .as("%s -> %s must be forbidden", from, to)
                            .isFalse();
                }
            }
        }
    }
}