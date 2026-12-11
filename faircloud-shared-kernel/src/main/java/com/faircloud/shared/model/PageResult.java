package com.faircloud.shared.model;

import java.util.List;

/**
 * 分页返回对象 DTO对象，application传输数据使用
 *
 * @author Felix Cheng
 */
public record PageResult<T extends DTO>(List<T> records, Long total) {
}
