package com.foundry.framework.shiro.web.filter.csrf;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import com.foundry.common.constant.ShiroConstants;

class CsrfValidateFilterTest
{
    @Test
    void shouldValidateAgainstHttpSessionToken()
    {
        CsrfValidateFilter filter = new CsrfValidateFilter();
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/manage/system/user/add");
        request.getSession().setAttribute(ShiroConstants.CSRF_TOKEN, "token-abc-123");

        assertTrue(filter.validateResponse(request, "token-abc-123"));
        assertFalse(filter.validateResponse(request, "wrong-token"));
        assertFalse(filter.validateResponse(request, ""));
        assertFalse(filter.validateResponse(request, null));
    }

    @Test
    void shouldRejectWhenSessionHasNoToken()
    {
        CsrfValidateFilter filter = new CsrfValidateFilter();
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/manage/system/user/add");
        assertFalse(filter.validateResponse(request, "any-token"));
    }
}
