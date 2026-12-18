package com.example.fusionsystem.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.fusionsystem.common.Result;
import com.example.fusionsystem.enity.Seller;
import com.example.fusionsystem.service.ISellerService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*前端控制器*/
@RestController
@RequestMapping("/seller")
public class SellerController {
    @Resource
    private ISellerService sellerService;

    @PostMapping
    public Result save(@RequestBody Seller seller) {
        // 如果是新增(id为null)或者密码字段有值,则需要加密密码
        if (seller.getId() == null || (seller.getPassword() != null && !seller.getPassword().isEmpty())) {
            // 检查密码是否已经是BCrypt格式(以$2a$开头)
            if (seller.getPassword() != null && !seller.getPassword().startsWith("$2a$")) {
                // 使用BCrypt加密密码
                String hashPwd = BCrypt.hashpw(seller.getPassword(), BCrypt.gensalt());
                seller.setPassword(hashPwd);
            }
        }
        return Result.success(sellerService.saveOrUpdate(seller));
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        return Result.success(sellerService.removeById(id));
    }

    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        return Result.success(sellerService.removeByIds(ids));
    }

    @GetMapping
    public Result findAll() {
        return Result.success(sellerService.list());
    }

    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {
        return Result.success(sellerService.getById(id));
    }

    @GetMapping("/page")
    public Result findPage(@RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(defaultValue = "") String keyword) {

        LambdaQueryWrapper<Seller> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Seller::getId);

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Seller::getNickname, keyword);
        }

        return Result.success(sellerService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

}
