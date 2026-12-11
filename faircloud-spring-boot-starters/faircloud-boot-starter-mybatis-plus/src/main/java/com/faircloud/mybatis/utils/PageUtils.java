package com.faircloud.mybatis.utils;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.faircloud.shared.model.*;

import java.util.List;

/**
 * page utils
 *
 * @author Felix Cheng
 */
public class PageUtils {

    public static IPage page(PageRequest query) {
        return Page.of(query.getPageNumber(), query.getPageSize());
    }

    public static <T extends DTO> PageResponse<T> result(IPage<T> page) {
        PageResponse<T> result = new PageResponse<>();
        result.setTotal(page.getTotal());
        result.setRecords(page.getRecords());
        result.setPageNumber((int) page.getCurrent());
        result.setPageSize((int) page.getSize());
        return result;
    }

    public static <T extends DTO> PageCursorResult<T> result(PageCursorQuery query, List<T> data) {
        PageCursorResult<T> result = new PageCursorResult<>();
        if (data.size() > query.getMaxItems()) {
            data.removeLast();
            result.setData(data);
            result.setIsTruncated(true);
        } else {
            result.setData(data);
            result.setIsTruncated(false);
        }
        return result;
    }
}
