package com.supermarketmaster.service;

import com.supermarketmaster.annotation.RequireRole;
import com.supermarketmaster.common.BusinessException;
import com.supermarketmaster.common.Result;
import com.supermarketmaster.dto.CategoryDTO;
import com.supermarketmaster.entity.Category;
import com.baomidou.mybatisplus.extension.service.IService;
import com.supermarketmaster.vo.CategoryVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品分类表 服务类
 * @since 2026-02-10
 */

public interface CategoryService extends IService<Category> {

    // 获取分类树
    List<CategoryVO> getCategoryTree();

    // 获取子分类列表
    List<CategoryVO> getChildren(Integer parentId);

    // 获取所有分类（平铺）
    List<CategoryVO> getAllCategories();

    // 添加分类
    boolean addCategory(CategoryDTO categoryDTO);

    // 修改分类
    boolean updateCategory(CategoryDTO categoryDTO);

    // 删除分类
    boolean deleteCategory(Integer id);

    // 检查是否有子分类
    boolean hasChildren(Integer id);

    // 检查是否有商品
    boolean hasGoods(Integer id);
}

