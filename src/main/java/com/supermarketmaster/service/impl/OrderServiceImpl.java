package com.supermarketmaster.service.impl;

import com.supermarketmaster.entity.Order;
import com.supermarketmaster.mapper.OrderMapper;
import com.supermarketmaster.service.OrderService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 订单表 服务实现类
 * </p>
 *
 * @author baomidou
 * @since 2026-02-10
 */
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

}
