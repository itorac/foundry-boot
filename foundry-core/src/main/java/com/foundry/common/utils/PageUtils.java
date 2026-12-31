package com.foundry.common.utils;

import java.util.ArrayList;
import java.util.List;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foundry.common.exception.ServiceException;
import com.foundry.common.exception.UtilException;
import com.foundry.common.core.page.PageDomain;
import com.foundry.common.core.page.TableSupport;
import com.foundry.common.utils.sql.SqlUtil;

/**
 * 分页工具类（MyBatis-Plus 分页内核）
 * <p>通过线程上下文保存当前请求的 MP {@link Page}，由 {@code PageParamInterceptor}
 * 注入 MyBatis 参数并交由 {@code PaginationInnerInterceptor} 完成 count 与 LIMIT 改写。</p>
 */
public class PageUtils
{
    private static final ThreadLocal<Page<?>> PAGE_HOLDER = new ThreadLocal<>();

    /**
     * 设置请求分页数据
     */
    public static <T> Page<T> startPage()
    {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        int pageNum = pageDomain.getPageNum() == null ? 1 : pageDomain.getPageNum();
        if (pageNum < 1)
        {
            pageNum = 1;
        }
        int pageSize = pageDomain.getPageSize() == null ? 10 : pageDomain.getPageSize();
        if (pageSize < 1)
        {
            pageSize = 10;
        }
        if (pageSize > 500)
        {
            pageSize = 500;
        }
        Page<T> page = new Page<>(pageNum, pageSize);
        String orderBy = safeOrderBy(pageDomain.getOrderBy());
        for (OrderItem item : parseOrders(orderBy))
        {
            page.addOrder(item);
        }
        PAGE_HOLDER.set(page);
        return page;
    }

    /**
     * 仅设置排序（对应原 PageHelper.orderBy 语义）
     */
    public static void setOrderBy(String orderBy)
    {
        String validatedOrderBy = safeOrderBy(orderBy);
        Page<?> page = PAGE_HOLDER.get();
        if (page == null)
        {
            page = new Page<>(1, -1);
            PAGE_HOLDER.set(page);
        }
        for (OrderItem item : parseOrders(validatedOrderBy))
        {
            page.addOrder(item);
        }
    }

    /**
     * 获取当前线程分页对象（由 MyBatis-Plus 写回 total）
     */
    public static Page<?> getPage()
    {
        return PAGE_HOLDER.get();
    }

    /**
     * 获取并清理当前线程分页对象
     */
    public static Page<?> getAndClearPage()
    {
        Page<?> page = PAGE_HOLDER.get();
        PAGE_HOLDER.remove();
        return page;
    }

    /**
     * 清理分页的线程变量
     */
    public static void clearPage()
    {
        PAGE_HOLDER.remove();
    }

    private static String safeOrderBy(String orderBy)
    {
        try
        {
            return SqlUtil.escapeOrderBySql(orderBy);
        }
        catch (UtilException e)
        {
            throw new ServiceException(e.getMessage());
        }
    }

    /**
     * 解析安全 orderBy 字符串为 MP OrderItem 集合
     */
    public static List<OrderItem> parseOrders(String orderBy)
    {
        List<OrderItem> orders = new ArrayList<>();
        if (StringUtils.isEmpty(orderBy))
        {
            return orders;
        }
        for (String part : orderBy.split(","))
        {
            String trimmed = part.trim();
            if (trimmed.isEmpty())
            {
                continue;
            }
            String[] tokens = trimmed.split("\\s+");
            String column = tokens[0].trim();
            if (!column.matches("[a-zA-Z0-9_.]+"))
            {
                continue;
            }
            boolean asc = tokens.length < 2 || !"desc".equalsIgnoreCase(tokens[1]);
            orders.add(asc ? OrderItem.asc(column) : OrderItem.desc(column));
        }
        return orders;
    }
}
