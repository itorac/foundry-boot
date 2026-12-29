package com.foundry.framework.shiro.rememberMe;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Base64;
import java.util.EnumSet;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.foundry.common.utils.security.CipherUtils;

/**
 * 本地 RememberMe 密钥持久化：未配置 shiro.cookie.cipherKey 时复用同一密钥，
 * 避免重启后浏览器残留 Cookie 解密报 AEADBadTagException: Tag mismatch。
 * 生产环境仍由 prod profile 强制要求显式配置 SHIRO_CIPHER_KEY。
 *
 * @author itorac
 */
public final class LocalRememberMeKeyStore
{
    private static final Logger log = LoggerFactory.getLogger(LocalRememberMeKeyStore.class);

    private static final String KEY_FILE_PROPERTY = "SHIRO_CIPHER_KEY_FILE";

    private static final String DEFAULT_RELATIVE_PATH = ".foundry/remember-me.key";

    private LocalRememberMeKeyStore()
    {
    }

    public static byte[] loadOrCreate()
    {
        return loadOrCreate(defaultPath());
    }

    /** 供测试使用，可指定密钥文件路径 */
    public static byte[] loadOrCreate(Path keyFile)
    {
        try
        {
            byte[] existing = readKey(keyFile);
            if (existing != null)
            {
                return existing;
            }
            byte[] generated = CipherUtils.generateNewKey(128, "AES").getEncoded();
            writeKey(keyFile, generated);
            log.info("已生成本地 RememberMe 密钥并持久化至 {}（重启后复用；生产请配置 SHIRO_CIPHER_KEY）", keyFile);
            return generated;
        }
        catch (FileAlreadyExistsException e)
        {
            try
            {
                byte[] concurrent = readKey(keyFile);
                if (concurrent != null)
                {
                    return concurrent;
                }
            }
            catch (IOException ignored)
            {
                // 回退到随机密钥
            }
        }
        catch (Exception e)
        {
            log.warn("无法持久化本地 RememberMe 密钥（{}），本次启动使用随机密钥，重启后旧 Cookie 将失效: {}",
                    keyFile, e.getMessage());
        }
        return CipherUtils.generateNewKey(128, "AES").getEncoded();
    }

    private static Path defaultPath()
    {
        String configured = System.getProperty(KEY_FILE_PROPERTY);
        if (configured == null || configured.isBlank())
        {
            configured = System.getenv(KEY_FILE_PROPERTY);
        }
        if (configured != null && !configured.isBlank())
        {
            return Paths.get(configured);
        }
        return Paths.get(System.getProperty("user.home"), DEFAULT_RELATIVE_PATH);
    }

    private static byte[] readKey(Path keyFile) throws IOException
    {
        if (!Files.isRegularFile(keyFile))
        {
            return null;
        }
        String content = Files.readString(keyFile, StandardCharsets.UTF_8).trim();
        if (content.isEmpty())
        {
            return null;
        }
        byte[] key;
        try
        {
            key = Base64.getDecoder().decode(content);
        }
        catch (IllegalArgumentException e)
        {
            log.warn("本地 RememberMe 密钥文件 {} 不是合法 Base64，将重新生成", keyFile);
            return null;
        }
        if (key.length != 16 && key.length != 24 && key.length != 32)
        {
            log.warn("本地 RememberMe 密钥文件 {} 不是合法的 128/192/256 位 AES 密钥，将重新生成", keyFile);
            return null;
        }
        return key;
    }

    private static void writeKey(Path keyFile, byte[] key) throws IOException
    {
        Path parent = keyFile.toAbsolutePath().getParent();
        if (parent != null)
        {
            Files.createDirectories(parent);
        }
        StandardOpenOption[] options = Files.exists(keyFile)
                ? new StandardOpenOption[] { StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE }
                : new StandardOpenOption[] { StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE };
        Files.writeString(keyFile, Base64.getEncoder().encodeToString(key), StandardCharsets.UTF_8, options);
        try
        {
            Set<PosixFilePermission> perms = EnumSet.of(
                    PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE);
            Files.setPosixFilePermissions(keyFile, perms);
        }
        catch (UnsupportedOperationException ignored)
        {
            // Windows 文件系统不支持 POSIX 权限
        }
    }
}
