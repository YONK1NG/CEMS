package com.cems.send.internal;
import com.cems.common.enums.*;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.common.validation.BusinessInputs;
public final class SendPolicy {
    private SendPolicy() {}
    public static SendStatus target(SendStatus from, SendAction action) {
        return switch(action) {
            case ACCEPT -> require(from,SendStatus.PENDING,SendStatus.ACCEPTED);
            case VERIFY -> require(from,SendStatus.ACCEPTED,SendStatus.VERIFIED);
            case COLLECT -> require(from,SendStatus.VERIFIED,SendStatus.COLLECTED);
            case DISPATCH -> require(from,SendStatus.COLLECTED,SendStatus.DISPATCHED);
            case CANCEL -> require(from,SendStatus.PENDING,SendStatus.CANCELLED);
            case REJECT -> {
                if(from!=SendStatus.PENDING && from!=SendStatus.ACCEPTED && from!=SendStatus.VERIFIED) throw state();
                yield SendStatus.REJECTED;
            }
            case SUBMIT -> { if(from!=null) throw state(); yield SendStatus.PENDING; }
        };
    }
    public static void rejection(SendStatus from,Boolean received,Boolean returned) {
        if(received==null || returned==null || !received.equals(returned) || (from==SendStatus.VERIFIED && !received)) throw BusinessInputs.invalid();
    }
    public static String phone(String raw) {
        String v=BusinessInputs.text(raw,32);
        if(!v.matches("[0-9+() -]{1,32}")) throw BusinessInputs.invalid();
        return v;
    }
    private static SendStatus require(SendStatus actual,SendStatus expected,SendStatus target) { if(actual!=expected) throw state(); return target; }
    private static BusinessException state() { return new BusinessException(ErrorCode.INVALID_STATE); }
}
