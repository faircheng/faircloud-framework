package com.faircloud.shared.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 游标分页返回参数
 *
 * @author Felix Cheng
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "游标分页返回参数")
public class PageCursorResult<T extends DTO> extends DTO {

    @Schema(description = "当请求的返回结果被截断时，可以使用Marker获取从当前截断位置之后的内容")
    private String marker;

    @Schema(description = "请求返回结果是否被截断")
    private Boolean isTruncated;

    @Schema(description = "返回对象")
    private List<T> data;
}
