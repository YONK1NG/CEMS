package com.cems.statistics.service.impl;
import com.cems.common.enums.*;
import com.cems.common.security.UserContext;
import com.cems.common.time.*;
import com.cems.receive.internal.OverduePolicy;
import com.cems.statistics.internal.StatisticsPolicy;
import com.cems.statistics.mapper.StatisticsMapper;
import com.cems.statistics.service.StatisticsService;
import com.cems.statistics.vo.*;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
@Service
public class StatisticsServiceImpl implements StatisticsService {
    private final StatisticsMapper mapper;
    private final BusinessClock clock;
    private final OverduePolicy overduePolicy;
    public StatisticsServiceImpl(StatisticsMapper mapper, BusinessClock clock, OverduePolicy overduePolicy) {
        this.mapper = mapper; this.clock = clock; this.overduePolicy = overduePolicy;
    }
    @Override @Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ)
    public StatisticsVO overview(String from, String to) {
        UserContext.requireRole(UserRole.STAFF, UserRole.ADMIN);
        var range = DateRange.required(from, to);
        var now = clock.now();
        var cutoff = overduePolicy.cutoff(now);
        int threshold = Math.toIntExact(ChronoUnit.HOURS.between(cutoff, now));
        long overdue = mapper.overdue(cutoff), pending = mapper.pendingSignature();
        long receive = mapper.receiveCount(range.from(), range.to());
        long send = mapper.sendCount(range.from(), range.to());
        long dispatched = mapper.dispatchedCount(range.from(), range.to());
        long signed = mapper.signedCount(range.from(), range.to());
        return new StatisticsVO(BusinessClock.toApiTime(now), range.from().toLocalDate().toString(),
                range.to().toLocalDate().toString(), threshold, overdue, pending, receive, send,
                dispatched, signed, StatisticsPolicy.signatureRate(signed, receive));
    }
    @Override @Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ)
    public DistributionVO distribution(String from, String to) {
        UserContext.requireRole(UserRole.STAFF, UserRole.ADMIN);
        var range = DateRange.required(from, to);
        var now = clock.now();
        return new DistributionVO(BusinessClock.toApiTime(now), range.from().toLocalDate().toString(),
                range.to().toLocalDate().toString(),
                StatisticsPolicy.complete(ReceiveStatus.values(), mapper.receiveDistribution(range.from(), range.to())),
                StatisticsPolicy.complete(SendStatus.values(), mapper.sendDistribution(range.from(), range.to())));
    }
}
