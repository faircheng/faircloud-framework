package com.faircloud.shared.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Collections;
import java.util.List;

/**
 * 分页返回对象（API 响应，不继承 PageRequest，不携带校验注解）
 *
 * @author Felix Cheng
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "分页返回对象")
public class PageResponse<T extends DTO> extends DTO {

    @Schema(description = "当前页")
    private Integer pageNumber;

    @Schema(description = "每页显示条数")
    private Integer pageSize;

    @Schema(description = "查询数据列表")
    private List<T> records = Collections.emptyList();

    @Schema(description = "总数")
    private Long total;
}
