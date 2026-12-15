package com.cems.masterdata;
import com.cems.common.exception.BusinessException;
import com.cems.masterdata.internal.MasterInputs;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class MasterInputsTest {
    @Test void codeAndNameBoundaries() {
        assertEquals("A_1-",MasterInputs.code(" A_1- "));
        assertThrows(BusinessException.class, () -> MasterInputs.code("abc"));
        assertThrows(BusinessException.class, () -> MasterInputs.code("A".repeat(33)));
        assertThrows(BusinessException.class, () -> MasterInputs.name("  "));
        assertEquals("😀".repeat(64),MasterInputs.name("😀".repeat(64)));
        assertThrows(BusinessException.class, () -> MasterInputs.name("😀".repeat(65)));
    }
}
