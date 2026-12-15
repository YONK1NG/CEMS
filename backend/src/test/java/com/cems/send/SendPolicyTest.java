package com.cems.send;
import com.cems.common.enums.*;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.common.validation.DecimalValidator;
import com.cems.send.internal.SendPolicy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SendPolicyTest {
    @Test void completeStateMatrix(){
        for(SendStatus from:SendStatus.values()) for(SendAction action:SendAction.values()) {
            SendStatus expected=switch(action){
                case ACCEPT -> from==SendStatus.PENDING?SendStatus.ACCEPTED:null;
                case VERIFY -> from==SendStatus.ACCEPTED?SendStatus.VERIFIED:null;
                case COLLECT -> from==SendStatus.VERIFIED?SendStatus.COLLECTED:null;
                case DISPATCH -> from==SendStatus.COLLECTED?SendStatus.DISPATCHED:null;
                case CANCEL -> from==SendStatus.PENDING?SendStatus.CANCELLED:null;
                case REJECT -> switch(from){case PENDING,ACCEPTED,VERIFIED -> SendStatus.REJECTED;default -> null;};
                case SUBMIT -> null;
            };
            if(expected==null)assertEquals(ErrorCode.INVALID_STATE,assertThrows(BusinessException.class,()->SendPolicy.target(from,action)).error());
            else assertEquals(expected,SendPolicy.target(from,action));
        }
        assertEquals(SendStatus.PENDING,SendPolicy.target(null,SendAction.SUBMIT));
    }
    @Test void rejectFlags(){
        for(var s:new SendStatus[]{SendStatus.PENDING,SendStatus.ACCEPTED,SendStatus.VERIFIED}){
            assertDoesNotThrow(()->SendPolicy.rejection(s,true,true));
            assertThrows(BusinessException.class,()->SendPolicy.rejection(s,true,false));
            assertThrows(BusinessException.class,()->SendPolicy.rejection(s,false,true));
            assertThrows(BusinessException.class,()->SendPolicy.rejection(s,null,null));
            if(s==SendStatus.VERIFIED)assertThrows(BusinessException.class,()->SendPolicy.rejection(s,false,false));else assertDoesNotThrow(()->SendPolicy.rejection(s,false,false));
        }
    }
    @Test void weightAndFeeBoundaries(){
        assertEquals("9999999.999",DecimalValidator.parseWeight("9999999.999").toPlainString());
        assertEquals("99999999.99",DecimalValidator.parseFee("99999999.99").toPlainString());
        assertEquals("0.00",DecimalValidator.parseFee("0.00").toPlainString());
        for(String v:new String[]{"0.000","-1.000","1.00","1.0000","10000000.000","1e3"})assertThrows(BusinessException.class,()->DecimalValidator.parseWeight(v));
        for(String v:new String[]{"-1.00","1.0","100000000.00","1e3"})assertThrows(BusinessException.class,()->DecimalValidator.parseFee(v));
    }
    @Test void phoneValidation(){assertEquals("+86 (010) 1234-5678",SendPolicy.phone(" +86 (010) 1234-5678 "));assertThrows(BusinessException.class,()->SendPolicy.phone("abc"));assertThrows(BusinessException.class,()->SendPolicy.phone("   "));}
}
