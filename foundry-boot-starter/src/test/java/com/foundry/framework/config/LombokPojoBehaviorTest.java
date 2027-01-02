package com.foundry.framework.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.foundry.common.core.domain.Ztree;
import com.foundry.common.core.page.PageDomain;
import com.foundry.common.core.page.TableDataInfo;
import com.foundry.common.core.session.OnlineSession;
import com.foundry.common.utils.poi.ExcelSheet;

class LombokPojoBehaviorTest
{
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void ztreeShouldKeepLowercasePIdAccessorsAndJsonKey() throws Exception
    {
        Ztree node = new Ztree();
        node.setpId(10L);
        node.setId(1L);
        node.setName("系统管理");
        node.setChecked(true);

        assertEquals(10L, node.getpId());
        String json = objectMapper.writeValueAsString(node);
        assertTrue(json.contains("\"pId\":10"), "Jackson 序列化键应保持为 pId: " + json);
        assertFalse(json.contains("\"PId\""), "不应出现大写 PId 属性: " + json);
    }

    @Test
    void pageDomainShouldKeepCustomOrderAndReasonableLogic() throws Exception
    {
        PageDomain page = new PageDomain();
        page.setPageNum(2);
        page.setPageSize(20);
        page.setOrderByColumn("createTime");
        assertEquals(2, page.getPageNum());
        assertEquals("create_time asc", page.getOrderBy());
        assertEquals(Boolean.TRUE, page.getReasonable());
        page.setReasonable(null);
        assertEquals(Boolean.TRUE, page.getReasonable());

        Ztree back = objectMapper.readValue(objectMapper.writeValueAsString(nodeFixture()), Ztree.class);
        assertEquals(5L, back.getpId());
    }

    private Ztree nodeFixture()
    {
        Ztree z = new Ztree();
        z.setpId(5L);
        return z;
    }

    @Test
    void tableDataAndOnlineSessionAccessorsShouldWork() throws Exception
    {
        TableDataInfo info = new TableDataInfo(List.of("a"), 1L);
        info.setCode(0);
        info.setMsg("ok");
        info.setRows(List.of("x", "y"));
        assertEquals(1L, info.getTotal());
        assertEquals(2, info.getRows().size());
        assertEquals(0, info.getCode());

        OnlineSession session = new OnlineSession();
        session.setHost("127.0.0.1");
        session.setBrowser("Chrome");
        session.markAttributeChanged();
        assertEquals("127.0.0.1", session.getHost());
        assertTrue(session.isAttributeChanged());

        ExcelSheet<String> sheet = new ExcelSheet<>("测试", List.of("x"), String.class, "标题");
        assertEquals("测试", sheet.getSheetName());
        sheet.setSheetName("新名称");
        assertEquals("新名称", sheet.getSheetName());
    }
}
