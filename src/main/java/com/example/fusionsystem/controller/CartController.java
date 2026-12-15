package com.example.fusionsystem.controller;

import cn.hutool.core.util.StrUtil;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.fusionsystem.common.Result;
import com.example.fusionsystem.enity.Cart;
import com.example.fusionsystem.enity.PageResult;
import com.example.fusionsystem.service.ICartService;
import com.example.fusionsystem.utils.TokenUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.*;

import java.util.List;


/*前端控制器*/
@Slf4j
@RestController
@RequestMapping("/cart")
public class CartController {
    @Resource
    private ICartService cartService;

    @PostMapping
    public Result save(@RequestBody Cart cart) {
        Integer userId = TokenUtils.getCurrentUser().getId();
        cart.setUserId(userId);

        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        wrapper.eq(Cart::getGoodsId, cart.getGoodsId());

        // 增量更新数量
        boolean updated = cartService.lambdaUpdate()
                .eq(Cart::getUserId, userId)
                .eq(Cart::getGoodsId, cart.getGoodsId())
                .setSql("number = number + " + cart.getNumber())
                .update();

        if (!updated) {
            // 更新失败，说明没有这条记录，新增
            cartService.save(cart);
        }

        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {

        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, TokenUtils.getCurrentUser().getId());
        wrapper.eq(Cart::getGoodsId, id);
        cartService.remove(wrapper);

        return Result.success(cartService.removeById(id));
    }

    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        return Result.success(cartService.removeByIds(ids));
    }

    @GetMapping
    public Result findAll() {
        return Result.success(cartService.list());
    }

    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {
        return Result.success(cartService.getById(id));
    }

    // 分页查询
    @GetMapping("/page")
    public Result findPage(@RequestParam Integer pageNum,
                @RequestParam Integer pageSize,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "ture") Boolean isUser) {
                
        log.info("分页查询：{},{},{},{}", pageNum, pageSize, keyword, isUser);
        Integer userId=null;
        if (isUser) {
            userId = TokenUtils.getCurrentUser().getId();
        }
        PageResult<Cart> pageResult = cartService.findPage(pageNum,pageSize,keyword,userId);
        return Result.success(pageResult);
    }

}
