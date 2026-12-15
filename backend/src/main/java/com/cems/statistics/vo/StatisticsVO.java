package com.cems.statistics.vo;
public record StatisticsVO(String asOf, String from, String to, int overdueThresholdHours,
        long overdueCount, long pendingSignatureCount, long receiveCount,
        long sendApplicationCount, long dispatchedCount, long signedOrArchivedCount,
        String signatureRate) {}
