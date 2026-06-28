package com.hpe.cms4g.cmb;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TestSCTPTest {

    @Test
    public void testTestSCTPClassExists() {
        assertNotNull(TestSCTP.class);
    }

    @Test
    public void testTestSCTPHasMainMethod() throws NoSuchMethodException {
        assertNotNull(TestSCTP.class.getMethod("main", String[].class));
    }

    @Test
    public void testTestSCTPMainMethodIsPublic() throws NoSuchMethodException {
        assertTrue(java.lang.reflect.Modifier.isPublic(
                TestSCTP.class.getMethod("main", String[].class).getModifiers()));
    }

    @Test
    public void testTestSCTPMainMethodIsStatic() throws NoSuchMethodException {
        assertTrue(java.lang.reflect.Modifier.isStatic(
                TestSCTP.class.getMethod("main", String[].class).getModifiers()));
    }
}
