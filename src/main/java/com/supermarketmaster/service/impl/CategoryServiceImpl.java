package com.supermarketmaster.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.supermarketmaster.common.BusinessException;
import com.supermarketmaster.dto.CategoryDTO;
import com.supermarketmaster.entity.Category;
import com.supermarketmaster.entity.Goods;
import com.supermarketmaster.mapper.CategoryMapper;
import com.supermarketmaster.mapper.GoodsMapper;
import com.supermarketmaster.service.CategoryService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.supermarketmaster.service.GoodsService;
import com.supermarketmaster.vo.CategoryVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 商品分类表 服务实现类
 * </p>
 *
 * @author baomidou
 * @since 2026-02-10
 */
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {
    @Autowired
    private GoodsMapper goodsMapper;   // 用于检查分类下是否有商品

    @Override
    public List<CategoryVO> getCategoryTree() {
        // 查询所有未删除的分类
        List<Category> list = lambdaQuery()
                .eq(Category::getDeleted, 0)
                .orderByAsc(Category::getSort)
                .list();

        // 转换为 VO
        List<CategoryVO> voList = list.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        // 构建树：parentId == 0 或 null 为根节点
        return buildTree(voList, 0);
    }

    /**
     * 递归构建树
     */
    private List<CategoryVO> buildTree(List<CategoryVO> all, Integer parentId) {
        return all.stream()
                .filter(item -> parentId.equals(item.getParentId()))
                .peek(item -> item.setChildren(buildTree(all, item.getId())))
                .collect(Collectors.toList());
    }

    @Override
    public List<CategoryVO> getChildren(Integer parentId) {
        List<Category> list = lambdaQuery()
                .eq(Category::getParentId, parentId)
                .eq(Category::getDeleted, 0)
                .orderByAsc(Category::getSort)
                .list();

        return list.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CategoryVO> getAllCategories() {
        List<Category> list = lambdaQuery()
                .eq(Category::getDeleted, 0)
                .orderByAsc(Category::getSort)
                .list();

        return list.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public boolean addCategory(CategoryDTO categoryDTO) {
        // 1. 校验分类名称是否已存在（同一父级下名称不能重复）
        Long parentId = categoryDTO.getParentId() == null ? 0L : categoryDTO.getParentId();
        boolean exists = lambdaQuery()
                .eq(Category::getParentId, parentId)
                .eq(Category::getName, categoryDTO.getName())
                .eq(Category::getDeleted, 0)
                .exists();

        if (exists) {
            throw new BusinessException("该分类名称已存在");
        }

        // 2. DTO -> Entity
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO, category);

        // 默认值设置
        if (category.getSort() == null) {
            category.setSort(0);
        }
        category.setDeleted((byte)0);

        // 3. 保存
        return save(category);
    }

    @Override
    public boolean updateCategory(CategoryDTO categoryDTO) {
        // 1. 检查分类是否存在
        Category existing = getById(categoryDTO.getId());
        if (existing == null || existing.getDeleted() == 1) {
            throw new BusinessException("分类不存在");
        }

        // 2. 名称冲突校验（排除自身）
        Long parentId = categoryDTO.getParentId() == null ? 0L : categoryDTO.getParentId();
        boolean exists = lambdaQuery()
                .eq(Category::getParentId, parentId)
                .eq(Category::getName, categoryDTO.getName())
                .ne(Category::getId, categoryDTO.getId())
                .eq(Category::getDeleted, 0)
                .exists();

        if (exists) {
            throw new BusinessException("该分类名称已存在");
        }

        // 3. 更新
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO, category);
        return updateById(category);
    }

    @Override
    public boolean deleteCategory(Integer id) {
        // 1. 检查是否有子分类
        if (hasChildren(id)) {
            throw new BusinessException("请先删除子分类");
        }

        // 2. 检查是否有商品关联
        if (hasGoods(id)) {
            throw new BusinessException("该分类下存在商品，无法删除");
        }

        // 3. 逻辑删除（推荐）或物理删除
        return lambdaUpdate()
                .eq(Category::getId, id)
                .set(Category::getDeleted, 1)
                .update();
    }

    @Override
    public boolean hasChildren(Integer id) {
        return lambdaQuery()
                .eq(Category::getParentId, id)
                .eq(Category::getDeleted, 0)
                .count() > 0;
    }

    @Override
    public boolean hasGoods(Integer categoryId) {
        return goodsMapper.selectCount(new LambdaQueryWrapper<Goods>()
                .eq(Goods::getCategoryId, categoryId)
                .eq(Goods::getDeleted, 0)) > 0;
    }

    private CategoryVO convertToVO(Category category) {
        if (category == null) {
            return null;
        }
        CategoryVO vo = new CategoryVO();
        BeanUtils.copyProperties(category, vo);
        // 初始化 children 为空列表，避免前端渲染时报错
        vo.setChildren(new ArrayList<>());
        return vo;
    }


}
