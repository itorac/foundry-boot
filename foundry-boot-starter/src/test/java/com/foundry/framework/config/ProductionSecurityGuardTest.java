package com.foundry.framework.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.Environment;
import org.springframework.test.util.ReflectionTestUtils;

class ProductionSecurityGuardTest
{
    @Test
    void shouldFailFastWhenSecretsMissingOrWeak()
    {
        Environment env = mock(Environment.class);
        when(env.getProperty("spring.datasource.druid.master.password")).thenReturn("123456");
        when(env.getProperty("shiro.cookie.cipherKey")).thenReturn("");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ProductionSecurityGuard.validate(env));
        assertTrue(ex.getMessage().contains("DB_PASSWORD"));
        assertTrue(ex.getMessage().contains("SHIRO_CIPHER_KEY"));
    }

    @Test
    void shouldPassWithStrongPasswordAndFixedCipherKey()
    {
        Environment env = mock(Environment.class);
        when(env.getProperty("spring.datasource.druid.master.password")).thenReturn("Str0ng!Db#Pass99");
        when(env.getProperty("shiro.cookie.cipherKey")).thenReturn("8Zt5nK2pQ7rS1uV9wX3yZA==");

        assertDoesNotThrow(() -> ProductionSecurityGuard.validate(env));
    }
}
