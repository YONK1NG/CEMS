package com.cems.receive.internal;

import java.time.LocalDateTime;
import java.time.Duration;
public final class PickupPolicy {
    private PickupPolicy(){}
    public record Decision(boolean success,int failedCount,LocalDateTime lastFailedAt,LocalDateTime lockedUntil,int remainingSeconds,boolean persist){}
    public static Decision evaluate(int count,LocalDateTime last,LocalDateTime until,LocalDateTime now,boolean matches){
        if(until!=null && now.isBefore(until)){
            long ms=Duration.between(now,until).toMillis();int seconds=(int)Math.min(600,Math.max(1,(ms+999)/1000));
            return new Decision(false,count,last,until,seconds,false);
        }
        if(until!=null)count=0;
        if(matches)return new Decision(true,0,null,null,0,true);
        int next=count+1;return new Decision(false,next,now,next==5?now.plusMinutes(10):null,next==5?600:0,true);
    }
}
