package com.foundry.framework.shiro.rememberMe;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LocalRememberMeKeyStoreTest
{
    @TempDir
    Path tempDir;

    @Test
    void shouldReusePersistedKeyAcrossRestart() throws Exception
    {
        Path keyFile = tempDir.resolve("nested/remember-me.key");

        byte[] first = LocalRememberMeKeyStore.loadOrCreate(keyFile);
        byte[] second = LocalRememberMeKeyStore.loadOrCreate(keyFile);

        assertEquals(16, first.length);
        assertArrayEquals(first, second);
        assertArrayEquals(first, Base64.getDecoder().decode(Files.readString(keyFile, StandardCharsets.UTF_8).trim()));
    }

    @Test
    void shouldRegenerateWhenKeyFileCorrupted() throws Exception
    {
        Path keyFile = tempDir.resolve("remember-me.key");
        byte[] original = LocalRememberMeKeyStore.loadOrCreate(keyFile);

        Files.writeString(keyFile, "not-a-valid-base64!!!", StandardCharsets.UTF_8);
        byte[] regenerated = LocalRememberMeKeyStore.loadOrCreate(keyFile);

        assertEquals(16, regenerated.length);
        assertArrayEquals(regenerated, LocalRememberMeKeyStore.loadOrCreate(keyFile));
        assertFalse(java.util.Arrays.equals(original, regenerated));
    }
}
