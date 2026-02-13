package com.supermarketmaster.service.impl;

import com.supermarketmaster.entity.OrderItem;
import com.supermarketmaster.mapper.OrderItemMapper;
import com.supermarketmaster.service.OrderItemService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 订单明细表 服务实现类
 * </p>
 *
 * @author baomidou
 * @since 2026-02-10
 */
@Service
public class OrderItemServiceImpl extends ServiceImpl<OrderItemMapper, OrderItem> implements OrderItemService {

}
