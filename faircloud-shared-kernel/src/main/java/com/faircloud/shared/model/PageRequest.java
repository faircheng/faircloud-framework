package com.faircloud.shared.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 分页请求参数（HTTP API 层使用）
 *
 * <p>作为 Controller 的请求入参，携带 Bean Validation 注解，由 Spring MVC 自动校验。
 * 应用层内部的分页查询对象请使用 {@link com.faircloud.shared.core.application.query.PageQuery}（record，不含校验注解）。
 *
 * @author Felix Cheng
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "分页查询对象")
public class PageRequest extends DTO {

    @NotNull
    @Min(value = 1)
    @Schema(description = "当前页", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer pageNumber;

    @NotNull
    @Min(value = 5)
    @Max(value = 1000)
    @Schema(description = "每页显示条数", example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer pageSize;

    @Schema(description = "排序字段", example = "id")
    private String sortBy;

    @Schema(description = "排序类型", example = "asc")
    private Boolean asc;
}
