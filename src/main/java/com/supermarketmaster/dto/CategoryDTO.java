package com.supermarketmaster.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CategoryDTO {
    private Integer id;

    @NotBlank(message = "分类名称不能为空")
    private String name;

    @NotNull(message = "父分类不能为空")
    private Integer parentId;

    private Integer level;
    private Integer sort;
    private String description;
}


