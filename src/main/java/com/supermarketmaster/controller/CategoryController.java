package com.supermarketmaster.controller;

import com.supermarketmaster.annotation.RequireRole;
import com.supermarketmaster.common.BusinessException;
import com.supermarketmaster.common.Result;
import com.supermarketmaster.dto.CategoryDTO;
import com.supermarketmaster.entity.Category;
import com.supermarketmaster.service.CategoryService;
import com.supermarketmaster.service.GoodsService;
import com.supermarketmaster.vo.CategoryVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品分类表 前端控制器
 * @since 2026-02-10
 */

@RestController
@RequestMapping("/category")
@RequireRole({"admin", "purchase", "inventory"})
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private GoodsService goodsService;

    /**
     * 获取分类树
     */
    @GetMapping("/tree")
    public Result<List<CategoryVO>> getCategoryTree() {
        List<CategoryVO> categoryTree = categoryService.getCategoryTree();
        return Result.success(categoryTree);
    }

    /**
     * 获取所有分类（下拉框用）
     */
    @GetMapping("/all")
    public Result<List<CategoryVO>> getAllCategories() {
        List<CategoryVO> categories = categoryService.getAllCategories();
        return Result.success(categories);
    }

    /**
     * 获取分类详情
     */
    @GetMapping("/{id}")
    public Result<CategoryVO> getCategoryById(@PathVariable Integer id) {
        Category category = categoryService.getById(id);
        if (category == null || category.getDeleted() == 1) {
            return Result.error("分类不存在");
        }

        CategoryVO vo = new CategoryVO();
        BeanUtils.copyProperties(category, vo);

        // 查询父分类名称
        if (category.getParentId() != 0) {
            Category parent = categoryService.getById(category.getParentId());
            if (parent != null) {
                vo.setParentName(parent.getName());
            }
        }

        return Result.success(vo);
    }

    /**
     * 添加分类
     */
    @PostMapping
    @RequireRole({"admin", "purchase"})
    public Result<Void> addCategory(@Validated @RequestBody CategoryDTO categoryDTO) {
        try {
            boolean saved = categoryService.addCategory(categoryDTO);
            if (saved) {
                return Result.success("添加成功");
            }
            return Result.error("添加失败");
        } catch (BusinessException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 修改分类
     */
    @PutMapping("/{id}")
    @RequireRole({"admin", "purchase"})
    public Result<Void> updateCategory(@PathVariable Integer id,
                                       @Validated @RequestBody CategoryDTO categoryDTO) {
        categoryDTO.setId(id);
        try {
            boolean updated = categoryService.updateCategory(categoryDTO);
            if (updated) {
                return Result.success("修改成功");
            }
            return Result.error("修改失败");
        } catch (BusinessException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/{id}")
    @RequireRole({"admin"})
    public Result<Void> deleteCategory(@PathVariable Integer id) {
        // 检查是否有子分类
        if (categoryService.hasChildren(id)) {
            return Result.error("该分类下有子分类，无法删除");
        }

        // 检查是否有商品
        if (goodsService.countByCategoryId(id) > 0) {
            return Result.error("该分类下有商品，无法删除");
        }

        boolean deleted = categoryService.deleteCategory(id);
        if (deleted) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }
}
