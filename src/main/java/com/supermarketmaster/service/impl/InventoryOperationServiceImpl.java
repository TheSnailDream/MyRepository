package com.supermarketmaster.service.impl;

import com.supermarketmaster.entity.InventoryOperation;
import com.supermarketmaster.mapper.InventoryOperationMapper;
import com.supermarketmaster.service.InventoryOperationService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 库存操作记录表 服务实现类
 * </p>
 *
 * @author baomidou
 * @since 2026-02-10
 */
@Service
public class InventoryOperationServiceImpl extends ServiceImpl<InventoryOperationMapper, InventoryOperation> implements InventoryOperationService {

}
