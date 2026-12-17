package com.Priyanshu.distributed_job_scheduler.service;

public class InvalidJobRequestException extends RuntimeException {

    public InvalidJobRequestException(String message) {
        super(message);
    }
}
