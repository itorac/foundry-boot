package com.foundry.framework.aspectj;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.aspectj.lang.JoinPoint;
import org.junit.jupiter.api.Test;
import com.foundry.common.core.domain.BaseEntity;
import com.foundry.common.core.domain.entity.SysRole;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.common.exception.ServiceException;

import java.util.ArrayList;
import java.util.List;

class DataScopeAspectTest
{
    @Test
    void shouldRejectMaliciousTableAlias()
    {
        SysUser user = new SysUser();
        assertThrows(ServiceException.class,
                () -> DataScopeAspect.dataScopeFilter(null, user, "u", "d; drop table sys_user--", "user_id", "dept_id", null));
        assertThrows(ServiceException.class,
                () -> DataScopeAspect.dataScopeFilter(null, user, "u", "d", "dept_id, 1=1", "dept_id", null));
    }

    @Test
    void shouldPassValidIdentifiers()
    {
        JoinPoint joinPoint = mock(JoinPoint.class);
        when(joinPoint.getArgs()).thenReturn(new Object[]{ new BaseEntity() });

        SysRole role = new SysRole();
        role.setRoleId(1L);
        role.setStatus("0");
        role.setDataScope("4");
        SysUser user = new SysUser();
        List<SysRole> roles = new ArrayList<>();
        roles.add(role);
        user.setRoles(roles);
        user.setDeptId(100L);
        user.setUserId(1L);

        assertDoesNotThrow(() -> DataScopeAspect.dataScopeFilter(joinPoint, user, "u", "d", "user_id", "dept_id", null));
    }
}
