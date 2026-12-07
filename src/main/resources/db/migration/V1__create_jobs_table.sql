CREATE TABLE jobs (
                      id               CHAR(36)      NOT NULL,
                      job_name         VARCHAR(100)  NOT NULL,
                      job_type         VARCHAR(30)   NOT NULL,
                      payload          JSON          NOT NULL,
                      status           VARCHAR(20)   NOT NULL,
                      scheduled_at     DATETIME(6)   NOT NULL,
                      max_retries      INT           NOT NULL DEFAULT 3,
                      attempt_count    INT           NOT NULL DEFAULT 0,
                      next_attempt_at  DATETIME(6)   NULL,
                      last_error       TEXT          NULL,
                      created_at       DATETIME(6)   NOT NULL,
                      updated_at       DATETIME(6)   NOT NULL,
                      version          BIGINT        NOT NULL DEFAULT 0,

                      PRIMARY KEY (id),

                      CONSTRAINT chk_jobs_status CHECK (status IN
                                                        ('SCHEDULED','QUEUED','RUNNING','RETRY_PENDING','COMPLETED','FAILED','CANCELLED')),
                      CONSTRAINT chk_jobs_max_retries CHECK (max_retries BETWEEN 0 AND 10),
                      CONSTRAINT chk_jobs_attempt_count CHECK (attempt_count >= 0)
);

-- Used by the scheduler to find due jobs (Day 11)
CREATE INDEX idx_jobs_status_scheduled_at ON jobs (status, scheduled_at);

-- Used by the scheduler to find retries that are due (Day 21)
CREATE INDEX idx_jobs_status_next_attempt_at ON jobs (status, next_attempt_at);

-- Used by the list API filters (Day 9)
CREATE INDEX idx_jobs_job_type ON jobs (job_type);
CREATE INDEX idx_jobs_created_at ON jobs (created_at);