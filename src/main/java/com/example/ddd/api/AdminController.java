package com.example.ddd.api;

import com.example.ddd.application.service.OrderApplicationService;
import com.example.ddd.domain.model.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * 管理端控制器 - 表示层
 */
@Controller
@RequestMapping("/admin")
public class AdminController {
    
    private final OrderApplicationService orderApplicationService;
    
    @Autowired
    public AdminController(OrderApplicationService orderApplicationService) {
        this.orderApplicationService = orderApplicationService;
    }
    
    // 管理端首页 - 订单列表
    @GetMapping
    public String adminHome(Model model) {
        List<Order> orders = orderApplicationService.getAllOrders();
        model.addAttribute("orders", orders);
        return "admin/index";
    }
    
    // 订单详情页
    @GetMapping("/orders/{orderId}")
    public String orderDetail(@PathVariable String orderId, Model model) {
        Order order = orderApplicationService.getOrder(orderId);
        model.addAttribute("order", order);
        return "admin/order-detail";
    }
}