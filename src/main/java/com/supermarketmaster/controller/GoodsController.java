package com.supermarketmaster.controller;

import com.supermarketmaster.common.BusinessException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.supermarketmaster.annotation.RequireRole;
import com.supermarketmaster.common.Result;
import com.supermarketmaster.dto.GoodsDTO;
import com.supermarketmaster.dto.GoodsQueryDTO;
import com.supermarketmaster.entity.Goods;
import com.supermarketmaster.service.GoodsService;
import com.supermarketmaster.vo.GoodsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品表 前端控制器
 * @since 2026-02-10
 */


@RestController
@RequestMapping("/goods")
@RequireRole({"admin", "purchase", "inventory", "cashier"})
public class GoodsController {

    @Autowired
    private GoodsService goodsService;

    /**
     * 商品分页查询
     */
    @GetMapping("/page")
    public Result<Page<GoodsVO>> getGoodsPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            GoodsQueryDTO queryDTO) {

        Page<Goods> page = new Page<>(pageNum, pageSize);
        Page<GoodsVO> goodsPage = goodsService.getGoodsPage(page, queryDTO);
        return Result.success(goodsPage);
    }

    /**
     * 获取商品详情
     */
    @GetMapping("/{id}")
    public Result<GoodsVO> getGoodsById(@PathVariable Integer id) {
        GoodsVO goodsVO = goodsService.getGoodsDetail(id);
        if (goodsVO == null) {
            return Result.error("商品不存在");
        }
        return Result.success(goodsVO);
    }

    /**
     * 添加商品
     */
    @PostMapping
    @RequireRole({"admin", "purchase"})
    public Result<Void> addGoods(@Validated @RequestBody GoodsDTO goodsDTO) {
        try {
            boolean saved = goodsService.addGoods(goodsDTO);
            if (saved) {
                return Result.success("添加成功");
            }
            return Result.error("添加失败");
        } catch (BusinessException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 修改商品
     */
    @PutMapping("/{id}")
    @RequireRole({"admin", "purchase"})
    public Result<Void> updateGoods(@PathVariable Integer id,
                                    @Validated @RequestBody GoodsDTO goodsDTO) {
        goodsDTO.setId(id);
        try {
            boolean updated = goodsService.updateGoods(goodsDTO);
            if (updated) {
                return Result.success("修改成功");
            }
            return Result.error("修改失败");
        } catch (BusinessException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除商品
     */
    @DeleteMapping("/{id}")
    @RequireRole({"admin"})
    public Result<Void> deleteGoods(@PathVariable Integer id) {
        boolean deleted = goodsService.removeById(id);
        if (deleted) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    /**
     * 批量删除商品
     */
    @DeleteMapping("/batch")
    @RequireRole({"admin"})
    public Result<Void> batchDelete(@RequestBody List<Integer> ids) {
        boolean deleted = goodsService.batchDelete(ids);
        if (deleted) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    /**
     * 修改商品状态
     */
    @PutMapping("/{id}/status")
    @RequireRole({"admin", "purchase"})
    public Result<Void> updateStatus(@PathVariable Integer id,
                                     @RequestParam Byte status) {
        Goods goods = new Goods();
        goods.setId(id);
        goods.setStatus(status);
        boolean updated = goodsService.updateById(goods);
        if (updated) {
            return Result.success(status == 1 ? "上架成功" : "下架成功");
        }
        return Result.error("操作失败");
    }

    /**
     * 批量修改状态
     */
    @PutMapping("/batch/status")
    @RequireRole({"admin", "purchase"})
    public Result<Void> batchUpdateStatus(@RequestParam List<Integer> ids,
                                          @RequestParam Integer status) {
        boolean updated = goodsService.batchUpdateStatus(ids, status);
        if (updated) {
            return Result.success("批量操作成功");
        }
        return Result.error("操作失败");
    }

    /**
     * 获取库存预警商品
     */
    @GetMapping("/warning")
    public Result<List<GoodsVO>> getWarningGoods() {
        List<GoodsVO> warningGoods = goodsService.getWarningGoods();
        return Result.success(warningGoods);
    }

    /**
     * 导出商品列表
     */
    @GetMapping("/export")
    @RequireRole({"admin", "purchase"})
    public void exportGoods(@RequestParam(required = false) String name,
                            @RequestParam(required = false) Integer categoryId,
                            HttpServletResponse response) {
        // 这里可以实现导出Excel的功能
        // 可以使用EasyExcel或Apache POI
    }
}