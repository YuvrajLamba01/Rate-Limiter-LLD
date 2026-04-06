package com.example.ratelimiter.core;

public interface TimeProvider {
    long currentTimeMillis();

    static TimeProvider system() {
        return System::currentTimeMillis;
    }
}
