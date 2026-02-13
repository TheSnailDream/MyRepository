package com.supermarketmaster.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.supermarketmaster.common.BusinessException;
import com.supermarketmaster.dto.GoodsDTO;
import com.supermarketmaster.dto.GoodsQueryDTO;
import com.supermarketmaster.entity.Category;
import com.supermarketmaster.entity.Goods;
import com.baomidou.mybatisplus.extension.service.IService;
import com.supermarketmaster.mapper.GoodsMapper;
import com.supermarketmaster.vo.GoodsVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品表 服务类
 * @since 2026-02-10
 */
// 接口扩展
public interface GoodsService extends IService<Goods> {

    // 商品分页查询
    Page<GoodsVO> getGoodsPage(Page<Goods> page, GoodsQueryDTO queryDTO);

    // 获取商品详情
    GoodsVO getGoodsDetail(Integer id);

    // 添加商品
    boolean addGoods(GoodsDTO goodsDTO);

    // 修改商品
    boolean updateGoods(GoodsDTO goodsDTO);

    // 批量修改商品状态
    boolean batchUpdateStatus(List<Integer> ids, Integer status);

    // 批量删除商品
    boolean batchDelete(List<Integer> ids);

    // 获取库存预警商品
    List<GoodsVO> getWarningGoods();

    // 根据分类获取商品数量
    Integer countByCategoryId(Integer categoryId);

    // 检查条形码是否已存在
    boolean existsByBarcode(String barcode, Integer excludeId);
}
