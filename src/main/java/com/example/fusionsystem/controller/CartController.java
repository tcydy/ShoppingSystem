package com.example.fusionsystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.fusionsystem.common.PageResult;
import com.example.fusionsystem.common.Result;
import com.example.fusionsystem.enity.Cart;
import com.example.fusionsystem.enity.Goods;
import com.example.fusionsystem.service.ICartService;
import com.example.fusionsystem.service.IGoodsService;
import com.example.fusionsystem.utils.TokenUtils;

import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


/*前端控制器*/
@Slf4j
@RestController
@RequestMapping("/cart")
public class CartController {
    @Resource
    private ICartService cartService;
    @Resource
    private IGoodsService goodsService;

    @PostMapping
    public Result add(@RequestBody Cart cart) {
        Integer userId = TokenUtils.getCurrentUser().getId();
        cart.setUserId(userId);
        cart.setCreateTime(LocalDateTime.now());
        cart.setChecked(true);
        //查找该用户下，是否存在同类商品，相同则合并，不同则新增
        try {
            cartService.add(cart);
        } catch (Exception e) {
            return Result.error("605",e.getMessage());
        }
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        return Result.success(cartService.removeById(id));
    }

    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        return Result.success(cartService.removeByIds(ids));
    }

    // 清空购物车
    @DeleteMapping("/clear")
    public Result clear() {
        Integer userId = TokenUtils.getCurrentUser().getId();

        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        return Result.success(cartService.remove(wrapper));
    }

    // 修改数量number
    @PutMapping("/updateNumber")
    public Result updateNumber(@RequestParam Integer id,
            @RequestParam(defaultValue = "") Integer number,
            @RequestParam Integer flag // =0 修改数量， =1 增加1， =2 减少1
    ) {
        Cart cart = cartService.getById(id);
        if (cart == null) {
            return Result.error("605", "购物车不存在该商品。");
        }
        Integer newnum = 0;
        if (flag == 0) {
            newnum = number;
        } else if (flag == 1) {
            newnum = cart.getNumber() + 1;
        } else {
            newnum = cart.getNumber() - 1;
        }

        if (newnum <= 0) {
            cartService.removeById(cart);
            return Result.success();
        }
        Goods goods = goodsService.getById(cart.getGoodsId());
        // 超出库存
        if (newnum > goods.getNumber()) {
            return Result.error("605", "超出商品库存。");
        }
        cart.setNumber(newnum);
        cart.setUpdateTime(LocalDateTime.now());
        return Result.success(cartService.save(cart));
    }

    //勾选或取消状态，返回 是否选中状态
    @PutMapping("/updateChecked/{id}")
    public Result updateChecked(@PathVariable Integer id) {
        Cart cart = cartService.getById(id);
        cart.setChecked(!cart.getChecked());
        cartService.updateById(cart);
        return Result.success(cart.getChecked());
    }

    //购物车合计预览（不包括优惠卷）
    @GetMapping("/summary")
    public Result summary() {
        Integer userId = TokenUtils.getCurrentUser().getId();
        BigDecimal sum = cartService.summary(userId);
        return Result.success(sum);
    }
    

    @GetMapping
    public Result findAll() {
        return Result.success(cartService.list());
    }

    //返回该用户所有已勾选的
    @GetMapping("/findChecked")
    public Result findChecked() {
        Integer userId = TokenUtils.getCurrentUser().getId();
        LambdaQueryWrapper<Cart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Cart::getUserId,userId);
        queryWrapper.eq(Cart::getChecked,true);
        return Result.success(cartService.list(queryWrapper));
    }

    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {
        return Result.success(cartService.getById(id));
    }

    // 分页查询
    @GetMapping("/findPage")
    public Result findPage(@RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "ture") Boolean isUser) {

        log.info("分页查询：{},{},{},{}", pageNum, pageSize, keyword, isUser);
        Integer userId = null;
        if (isUser) {
            userId = TokenUtils.getCurrentUser().getId();
        }
        PageResult<Cart> pageResult = cartService.findPage(pageNum, pageSize, keyword, userId);
        return Result.success(pageResult);
    }

}
