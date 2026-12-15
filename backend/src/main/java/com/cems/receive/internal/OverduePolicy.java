package com.cems.receive.internal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
@Component
public class OverduePolicy {
    private final int hours;
    public OverduePolicy(@Value("${CEMS_OVERDUE_HOURS:72}") int hours){if(hours<1)throw new IllegalArgumentException("Overdue hours must be positive");this.hours=hours;}
    public LocalDateTime cutoff(LocalDateTime now){return now.minusHours(hours);}
    public boolean overdue(String status,LocalDateTime first,LocalDateTime cutoff){return "NOTIFIED".equals(status)&&first!=null&&!first.isAfter(cutoff);}
}
