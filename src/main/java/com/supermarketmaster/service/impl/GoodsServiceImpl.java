package com.supermarketmaster.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.supermarketmaster.common.BusinessException;
import com.supermarketmaster.dto.GoodsDTO;
import com.supermarketmaster.dto.GoodsQueryDTO;
import com.supermarketmaster.entity.Category;
import com.supermarketmaster.entity.Goods;
import com.supermarketmaster.mapper.GoodsMapper;
import com.supermarketmaster.service.CategoryService;
import com.supermarketmaster.service.GoodsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.supermarketmaster.vo.GoodsVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品表 服务实现类
 * @since 2026-02-10
 */

@Service
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods> implements GoodsService {

    @Autowired
    private CategoryService categoryService;

    @Override
    public Page<GoodsVO> getGoodsPage(Page<Goods> page, GoodsQueryDTO queryDTO) {
        QueryWrapper<Goods> queryWrapper = new QueryWrapper<>();

        // 构建查询条件
        if (StringUtils.hasText(queryDTO.getName())) {
            queryWrapper.like("name", queryDTO.getName());
        }
        if (StringUtils.hasText(queryDTO.getBarcode())) {
            queryWrapper.eq("barcode", queryDTO.getBarcode());
        }
        if (queryDTO.getCategoryId() != null) {
            queryWrapper.eq("category_id", queryDTO.getCategoryId());
        }
        if (queryDTO.getMinStock() != null) {
            queryWrapper.ge("stock", queryDTO.getMinStock());
        }
        if (queryDTO.getMaxStock() != null) {
            queryWrapper.le("stock", queryDTO.getMaxStock());
        }
        if (queryDTO.getStatus() != null) {
            queryWrapper.eq("status", queryDTO.getStatus());
        }

        queryWrapper.eq("deleted", 0);

        // 排序
        if (StringUtils.hasText(queryDTO.getOrderBy())) {
            queryWrapper.orderBy(true, queryDTO.getAsc(), queryDTO.getOrderBy());
        } else {
            queryWrapper.orderByDesc("create_time");
        }

        Page<Goods> goodsPage = page(page, queryWrapper);

        // 转换为VO
        Page<GoodsVO> voPage = new Page<>();
        BeanUtils.copyProperties(goodsPage, voPage);

        List<GoodsVO> voList = goodsPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public GoodsVO getGoodsDetail(Integer id) {
        Goods goods = getById(id);
        if (goods == null || goods.getDeleted() == 1) {
            return null;
        }
        return convertToVO(goods);
    }

    @Override
    @Transactional
    public boolean addGoods(GoodsDTO goodsDTO) {
        // 检查条形码是否已存在
        if (StringUtils.hasText(goodsDTO.getBarcode()) &&
                existsByBarcode(goodsDTO.getBarcode(), null)) {
            throw new BusinessException("条形码已存在");
        }

        Goods goods = new Goods();
        BeanUtils.copyProperties(goodsDTO, goods);

        // 设置默认值
        if (goods.getStock() == null) {
            goods.setStock(0);
        }
        if (goods.getSafetyStock() == null) {
            goods.setSafetyStock(10);
        }
        if (goods.getStatus() == null) {
            goods.setStatus((byte) 1);
        }

        return save(goods);
    }

    @Override
    @Transactional
    public boolean updateGoods(GoodsDTO goodsDTO) {
        // 检查商品是否存在
        Goods existGoods = getById(goodsDTO.getId());
        if (existGoods == null || existGoods.getDeleted() == 1) {
            throw new BusinessException("商品不存在");
        }

        // 检查条形码是否重复
        if (StringUtils.hasText(goodsDTO.getBarcode()) &&
                existsByBarcode(goodsDTO.getBarcode(), goodsDTO.getId())) {
            throw new BusinessException("条形码已存在");
        }

        Goods goods = new Goods();
        BeanUtils.copyProperties(goodsDTO, goods);
        return updateById(goods);
    }

    @Override
    @Transactional
    public boolean batchUpdateStatus(List<Integer> ids, Integer status) {
        if (CollectionUtils.isEmpty(ids)) {
            return false;
        }

        return lambdaUpdate()
                .in(Goods::getId, ids)
                .set(Goods::getStatus, status)
                .update();
    }

    @Override
    @Transactional
    public boolean batchDelete(List<Integer> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return false;
        }

        return lambdaUpdate()
                .in(Goods::getId, ids)
                .set(Goods::getDeleted, 1)
                .update();
    }

    @Override
    public List<GoodsVO> getWarningGoods() {
        QueryWrapper<Goods> queryWrapper = new QueryWrapper<>();
        queryWrapper.lt("stock", "safety_stock");
        queryWrapper.eq("deleted", 0);
        queryWrapper.eq("status", 1);
        queryWrapper.orderByAsc("stock");

        List<Goods> goodsList = list(queryWrapper);
        return goodsList.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public Integer countByCategoryId(Integer categoryId) {
        QueryWrapper<Goods> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("category_id", categoryId);
        queryWrapper.eq("deleted", 0);
        return (int)count(queryWrapper);
    }

    @Override
    public boolean existsByBarcode(String barcode, Integer excludeId) {
        QueryWrapper<Goods> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("barcode", barcode);
        queryWrapper.eq("deleted", 0);
        if (excludeId != null) {
            queryWrapper.ne("id", excludeId);
        }
        return count(queryWrapper) > 0;
    }

    // 转换为VO
    private GoodsVO convertToVO(Goods goods) {
        GoodsVO vo = new GoodsVO();
        BeanUtils.copyProperties(goods, vo);

        // 查询分类名称
        Category category = categoryService.getById(goods.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }

        // 设置状态描述
        vo.setStatusDesc(goods.getStatus() == 1 ? "上架" : "下架");

        // 计算利润
        if (goods.getPurchasePrice() != null && goods.getSellingPrice() != null) {
            vo.setProfit(goods.getSellingPrice().subtract(goods.getPurchasePrice()));
        }

        // 检查是否需要预警
        if (goods.getStock() != null && goods.getSafetyStock() != null) {
            vo.setNeedWarning(goods.getStock() < goods.getSafetyStock());
        }

        return vo;
    }
}

