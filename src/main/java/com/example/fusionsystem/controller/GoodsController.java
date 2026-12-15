package com.example.fusionsystem.controller;

import cn.hutool.core.cartion.CartionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.fusionsystem.common.Result;
import com.example.fusionsystem.enity.Cart;
import com.example.fusionsystem.enity.Goods;
import com.example.fusionsystem.service.ICartService;
import com.example.fusionsystem.service.IGoodsService;
import com.example.fusionsystem.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/goods")
public class GoodsController {
    @Resource
    private IGoodsService goodsService;
    @Resource
    private ICartService cartService;

    @PostMapping
    public Result save(@RequestBody Goods goods) {
        if (goods.getId() == null) {
            goods.setSellerId(TokenUtils.getCurrentUser().getId());
            goods.setStatus(0);// 商品状态（0-上架，1-下架）
            goods.setCreateTime(LocalDateTime.now());
            if (goods.getShipment() == 0) {//0-包邮，1-邮费
                goods.setShipPrice(new BigDecimal("0"));
            } 
        }
        
        return Result.success(goodsService.saveOrUpdate(goods));
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        return Result.success(goodsService.removeById(id));
    }

    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        return Result.success(goodsService.removeByIds(ids));
    }

    //增加浏览量
    @PostMapping("/addView/{id}")
    public Result addView(@PathVariable Integer id) {
        Goods goods = goodsService.getById(id);
        goods.setNum(goods.getNum() + 1);
        goodsService.updateById(goods);
        return Result.success();
    }

    @GetMapping("/hot")
    public Result findALLHot() {
        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(Goods::getNum);
        queryWrapper.last("limit 12");
        List <Goods> goodsList = goodsService.list(queryWrapper);
        return Result.success(goodsList);
    }

    @GetMapping
    public Result findAll() {
        LambdaQueryWrapper<Goods> goodsLambdaQueryWrapper = new LambdaQueryWrapper<>();
        goodsLambdaQueryWrapper.orderByDesc(Goods::getNum);
        goodsLambdaQueryWrapper.eq(Goods::getStatus, "上架");
        List<Goods> goodsList = goodsService.list(goodsLambdaQueryWrapper);
        return Result.success(goodsList);
    }
    
    @GetMapping("/user/{id}")
    public Result user(@PathVariable Integer id) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getUserId,id);
        return Result.success(goodsService.list(wrapper));
    }


    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {

        Goods goods=goodsService.getById(id);

        LambdaQueryWrapper<Cart> wrapper=new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getItemId,id);
        wrapper.eq(Cart::getUserId,TokenUtils.getCurrentUser().getId());
        Cart one=cartService.getOne(wrapper);
        goods.setIsCarted(one!=null);

        return Result.success(goods);
    }


    @GetMapping("/front/page")
    public  Result findFrontPage(@RequestParam Integer pageNum,
                                 @RequestParam Integer pageSize,
                                 @RequestParam Integer typeId,
                                 @RequestParam String sortBy,
                                 @RequestParam(defaultValue = "")String keyword) {
        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();

        if (StrUtil.equals(sortBy, "all")) {
            queryWrapper.orderByDesc(Goods::getNum);
        } else if (StrUtil.equals(sortBy, "date")) {
            queryWrapper.orderByDesc(Goods::getDate);
        } else if (StrUtil.equals(sortBy, "price")) {
            queryWrapper.orderByAsc(Goods::getPrice);
        }

        if (typeId != 0) {
            queryWrapper.eq(Goods::getTypeId, typeId);
        }
        queryWrapper.eq(Goods::getStatus,"上架");

        if(StrUtil.isNotBlank(keyword)){
            queryWrapper.like(Goods::getName,keyword);
        }
        return Result.success(goodsService.page(new Page<>(pageNum,pageSize),queryWrapper));
    }

    @GetMapping("/cart/page")
    public Result findCartPage(@RequestParam Integer pageNum,
                           @RequestParam Integer pageSize,
                           @RequestParam(defaultValue = "") String keyword) {

        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId,TokenUtils.getCurrentUser().getId());
        List<Cart> cartlist = cartService.list(wrapper);

        if(CartionUtil.isEmpty(cartlist)){
            return Result.success(cartService.page(new Page<>(pageNum, pageSize), wrapper));
        }

        List<Integer>ids=new ArrayList<>();

        for(Cart cart:cartlist){
            ids.add(cart.getItemId());
        }

        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Goods::getId);

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Goods::getName, keyword);
        }

        queryWrapper.in(Goods::getId,ids);

        return Result.success(goodsService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

    @GetMapping("/page")
    public Result findPage(@RequestParam Integer pageNum,
                           @RequestParam Integer pageSize,
                           @RequestParam(defaultValue = "") String keyword) {
        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Goods::getId);

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Goods::getName, keyword);
        }
        return Result.success(goodsService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }
}


