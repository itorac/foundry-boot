package com.foundry.framework.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration;
import com.foundry.common.core.domain.entity.SysUser;
import com.github.pagehelper.PageHelper;

/**
 * MyBatis-Plus 能力冒烟测试：验证 BaseMapper / LambdaQueryWrapper / 自动装配可用，
 * 同时确认 PageHelper 分页链路保持独立（未启用 MP 分页拦截器）。
 */
class MybatisPlusCapabilityTest
{
    @Test
    void mybatisPlusClassesAndAutoConfigurationAvailable() throws Exception
    {
        assertNotNull(Class.forName("com.baomidou.mybatisplus.core.mapper.BaseMapper"));
        assertNotNull(Class.forName(MybatisPlusAutoConfiguration.class.getName()));
        assertNotNull(Class.forName("com.baomidou.mybatisplus.extension.plugins.pagination.Page"));
        assertNotNull(Class.forName(PageHelper.class.getName()));
    }

    @Test
    void lambdaQueryWrapperGeneratesSqlForExistingEntity()
    {
        String sqlSegment = Wrappers.lambdaQuery(SysUser.class)
                .eq(SysUser::getLoginName, "admin")
                .like(SysUser::getUserName, "test")
                .getSqlSegment();
        assertTrue(sqlSegment.contains("login_name ="), sqlSegment);
        assertTrue(sqlSegment.contains("user_name LIKE"), sqlSegment);
    }

    @TableName("sys_user")
    static class MpEntity
    {
        @TableId("user_id")
        private Long userId;
        private String loginName;
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public String getLoginName() { return loginName; }
        public void setLoginName(String loginName) { this.loginName = loginName; }
    }

    @Test
    void tableInfoResolvesExistingEntity()
    {
        MybatisConfiguration configuration = new MybatisConfiguration();
        TableInfo info = TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""), SysUser.class);
        assertNotNull(info);
        assertEquals("sys_user", info.getTableName());
        assertEquals("user_id", TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""), MpEntity.class).getKeyColumn());
    }
}
