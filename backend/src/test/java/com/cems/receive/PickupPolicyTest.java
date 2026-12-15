package com.cems.receive;
import com.cems.receive.internal.PickupPolicy;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
class PickupPolicyTest {
    private final LocalDateTime now=LocalDateTime.of(2026,12,6,10,0);
    @Test void firstFourFailuresAccumulate(){
        for(int i=0;i<4;i++){
            var d=PickupPolicy.evaluate(i,i==0?null:now.minusHours(2),null,now,false);
            assertFalse(d.success());assertEquals(i+1,d.failedCount());assertNull(d.lockedUntil());assertTrue(d.persist());
        }
    }
    @Test void fifthFailureLocksForTenMinutes(){var d=PickupPolicy.evaluate(4,now.minusMinutes(1),null,now,false);assertEquals(5,d.failedCount());assertEquals(now.plusMinutes(10),d.lockedUntil());assertEquals(600,d.remainingSeconds());}
    @Test void correctCodeDuringLockStillRejected(){var d=PickupPolicy.evaluate(5,now.minusMinutes(1),now.plusMinutes(9),now,true);assertFalse(d.success());assertFalse(d.persist());assertEquals(540,d.remainingSeconds());}
    @Test void lockRoundsUpSeconds(){var d=PickupPolicy.evaluate(5,now.minusMinutes(9),now.plusNanos(1_000_000),now,false);assertEquals(1,d.remainingSeconds());}
    @Test void expiryResetsCounter(){var d=PickupPolicy.evaluate(5,now.minusMinutes(10),now,now,false);assertEquals(1,d.failedCount());assertNull(d.lockedUntil());}
    @Test void successClearsCounter(){var d=PickupPolicy.evaluate(3,now.minusMinutes(1),null,now,true);assertTrue(d.success());assertEquals(0,d.failedCount());assertNull(d.lastFailedAt());assertNull(d.lockedUntil());}
}
