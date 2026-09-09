package com.mdtlabs.coreplatform.commonservice.common.contexts;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class InternalAssertionContextHolderTest {

    @AfterEach
    void clear() {
        InternalAssertionContextHolder.clear();
    }

    @Test
    void noValueSet_getReturnsNull() {
        Assertions.assertNull(InternalAssertionContextHolder.get());
    }

    @Test
    void setThenGet_returnsTheSetValue() {
        InternalAssertionContextHolder.set("signed-assertion");

        Assertions.assertEquals("signed-assertion", InternalAssertionContextHolder.get());
    }

    @Test
    void clear_removesTheValue() {
        InternalAssertionContextHolder.set("signed-assertion");

        InternalAssertionContextHolder.clear();

        Assertions.assertNull(InternalAssertionContextHolder.get());
    }
}
