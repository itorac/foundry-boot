package com.foundry.framework.shiro.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.common.utils.security.Md5Utils;
import com.foundry.system.mapper.SysUserMapper;

class SysPasswordServiceTest
{
    @Test
    void shouldGenerateAndMatchBCryptPassword()
    {
        SysPasswordService service = new SysPasswordService();
        String encoded = service.encryptPassword("admin", "Pass@2026", "salt");
        assertEquals(60, encoded.length());
        assertTrue(SysPasswordService.isBCrypt(encoded));

        SysUser user = new SysUser();
        user.setLoginName("admin");
        user.setPassword(encoded);
        user.setSalt("salt");
        assertTrue(service.matches(user, "Pass@2026"));
        assertFalse(service.matches(user, "WrongPass"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldMatchLegacyMd5AndUpgradeOnLogin() throws Exception
    {
        SysPasswordService service = new SysPasswordService();
        SysUserMapper mapper = mock(SysUserMapper.class);
        when(mapper.updatePasswordHash(anyLong(), anyString())).thenReturn(1);
        ReflectionTestUtils.setField(service, "userMapper", mapper);

        SysUser user = new SysUser();
        user.setUserId(1L);
        user.setLoginName("admin");
        user.setSalt("85dc35");
        user.setPassword(Md5Utils.hash("admin" + "123456" + "85dc35"));
        user.setPwdUpdateDate(new java.util.Date(1700000000000L));

        assertTrue(service.matches(user, "123456"));
        assertFalse(service.matches(user, "wrong"));

        // 模拟 validate 成功后的自动升级分支
        assertFalse(SysPasswordService.isBCrypt(user.getPassword()));
        service.upgradePasswordIfNeeded(user, "123456");

        verify(mapper, times(1)).updatePasswordHash(eq(1L), argThat(SysPasswordService::isBCrypt));
        assertTrue(SysPasswordService.isBCrypt(user.getPassword()));
        assertTrue(service.matches(user, "123456"));
    }

    @Test
    void md5FormatIsNotBCrypt()
    {
        assertFalse(SysPasswordService.isBCrypt("df635c793d3be593fc01836fab034ece"));
        assertFalse(SysPasswordService.isBCrypt(null));
        assertFalse(SysPasswordService.isBCrypt("$2a$10$short"));
    }
}
