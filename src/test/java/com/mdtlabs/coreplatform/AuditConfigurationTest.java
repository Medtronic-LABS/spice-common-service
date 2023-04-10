package com.mdtlabs.coreplatform;

import static org.mockito.Mockito.lenient;

import java.util.ArrayList;

import org.hibernate.EmptyInterceptor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.mdtlabs.coreplatform.common.model.entity.Audit;

/**
 * <p>
 * AuditConfigurationTest class used to test all possible positive
 * and negative cases for all methods and conditions used in AuditConfiguration
 * class.
 * </p>
 *
 * @author Nandhakumar Karthikeyan created on Feb 9, 2023
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuditConfigurationTest {

    @InjectMocks
    AuditConfiguration auditConfigurationTest;


    @Test
    void authenticationFilterTest() {
        AuthenticationFilter response = auditConfigurationTest.authenticationFilter();
        Assertions.assertNotNull(response);
    }

    @Test
    void hibernateInterceptorTest() {
        Object[] oldObj = new Object[1];
        oldObj[0] = "Test";
        Object[] newObj = new Object[1];
        newObj[0] = "Test1";
        String[] str = {"Test"};
        Boolean response = auditConfigurationTest.hibernateInterceptor().onFlushDirty(auditConfigurationTest, 1l, oldObj, newObj, str,
                null);
        Assertions.assertNotNull(response);
        Assertions.assertTrue(response);
    }

    @Test
    void hibernateInterceptorTestOnLoad() {
        Object[] oldObj = new Object[1];
        oldObj[0] = "Test";
        Object[] newObj = new Object[1];
        newObj[0] = "Test1";
        String[] str = {"Test"};
        Boolean response = auditConfigurationTest.hibernateInterceptor().onLoad(oldObj, newObj, str, str, null);
        Assertions.assertNotNull(response);
        Assertions.assertFalse(response);
    }

    @Test
    void hibernateInterceptorTestOnSave() {
        Boolean response = auditConfigurationTest.hibernateInterceptor().onSave(auditConfigurationTest, getClass(), null, null, null);
        Assertions.assertNotNull(response);
        Assertions.assertTrue(response);
    }

    @Test
    void hibernateInterceptorTestOnSaveFalse() {
        Audit audit = new Audit();
        Boolean response = auditConfigurationTest.hibernateInterceptor().onSave(audit, getClass(), null, null, null);
        Assertions.assertNotNull(response);
        Assertions.assertFalse(response);
    }

}
