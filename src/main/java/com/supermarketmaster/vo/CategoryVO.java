package com.supermarketmaster.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CategoryVO {
    private Integer id;
    private String name;
    private Integer parentId;
    private String parentName;
    private Integer level;
    private Integer sort;
    private String description;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 子分类
    private List<CategoryVO> children;
}
