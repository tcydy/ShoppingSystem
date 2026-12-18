package com.example.fusionsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.fusionsystem.common.PageResult;
import com.example.fusionsystem.enity.Cart;
import com.example.fusionsystem.enity.Goods;
import com.example.fusionsystem.mapper.CartMapper;
import com.example.fusionsystem.mapper.GoodsMapper;
import com.example.fusionsystem.service.ICartService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements ICartService {

    private final CartMapper cartMapper;
    private final GoodsMapper goodsMapper;

    CartServiceImpl(CartMapper cartMapper,GoodsMapper goodsMapper) {
        this.cartMapper = cartMapper;
        this.goodsMapper = goodsMapper;
    }

    // 分页查询
    @Override
    public PageResult<Cart> findPage(Integer pageNum, Integer pageSize, String keyword, Integer userId) {

        // 1.构建分页对象（MyBatis-Plus 分页插件自动生成 count 与 limit）
        Page<Cart> page = new Page<>(pageNum, pageSize);
        // 2.执行查询，结果与总条数会回填到 page
        List<Cart> cartList = cartMapper.list(page, keyword, userId);
        // 3.封装返回
        return new PageResult<Cart>(page.getTotal(), cartList);
    }

    @Override
    public BigDecimal summary(Integer userId) {
        return cartMapper.summary(userId);
    }

    @Transactional
    @Override
    public void add(Cart cart) {
        // 行锁锁住商品记录，其它请求阻塞直到事务提交
        Goods goods = goodsMapper.selectGoodsByIdForUpdate(cart.getGoodsId());
        if (goods == null || goods.getStatus()==1||goods.getNumber()<=0) {
            throw new RuntimeException("商品不存在");
        }
        Integer stock = goods.getNumber();

        Cart existCart = cartMapper.selectOne(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, cart.getUserId())
                        .eq(Cart::getGoodsId, cart.getGoodsId())
        );

        if (existCart != null) {
            int totalNum = existCart.getNumber() + cart.getNumber();
            if (totalNum > stock) {
                throw new RuntimeException("数量超出商品库存");
            }
            existCart.setNumber(totalNum);
            existCart.setUpdateTime(LocalDateTime.now());
            cartMapper.updateById(existCart);
        } else {
            if (cart.getNumber() > stock) {
                throw new RuntimeException("数量超出商品库存");
            }
            cartMapper.insert(cart);
        }
    }

}
