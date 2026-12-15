package com.cems.common.exception;

import com.cems.common.result.ErrorCode;
import com.cems.common.time.BusinessClock;
import java.time.LocalDateTime;
import java.util.Objects;

public final class BusinessException extends RuntimeException {
    private final ErrorCode error;
    private final Object data;
    private final Integer retryAfterSeconds;

    public BusinessException(ErrorCode error) {
        this(error, null, null);
        if (error == ErrorCode.PICKUP_CODE_WRONG || error == ErrorCode.PICKUP_LOCKED) {
            throw new IllegalArgumentException("Use the typed pickup error factory");
        }
    }
    private BusinessException(ErrorCode error, Object data, Integer retryAfterSeconds) {
        super(Objects.requireNonNull(error).message());
        this.error = error;
        this.data = data;
        this.retryAfterSeconds = retryAfterSeconds;
    }
    public ErrorCode error() { return error; }
    public Object data() { return data; }
    public Integer retryAfterSeconds() { return retryAfterSeconds; }

    public static BusinessException pickupWrong(int remainingAttempts) {
        if (remainingAttempts < 1 || remainingAttempts > 4) {
            throw new IllegalArgumentException("Invalid remaining attempts");
        }
        return new BusinessException(ErrorCode.PICKUP_CODE_WRONG,
                new PickupWrongVO(remainingAttempts), null);
    }
    public static BusinessException pickupLocked(LocalDateTime until, int seconds) {
        if (seconds < 1 || seconds > 600) throw new IllegalArgumentException("Invalid lock duration");
        return new BusinessException(ErrorCode.PICKUP_LOCKED,
                new PickupLockedVO(BusinessClock.toApiTime(Objects.requireNonNull(until)), seconds), seconds);
    }
    public record PickupWrongVO(int remainingAttempts) {}
    public record PickupLockedVO(String lockedUntil, int remainingSeconds) {}
}
