package com.example.fusionsystem.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.fusionsystem.common.Result;
import com.example.fusionsystem.common.WebSocketServer;
import com.example.fusionsystem.enity.Account;
import com.example.fusionsystem.enity.Chat;
import com.example.fusionsystem.service.IAdminService;
import com.example.fusionsystem.service.IChatService;
import com.example.fusionsystem.service.ISellerService;
import com.example.fusionsystem.service.IUserService;
import com.example.fusionsystem.utils.TokenUtils;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;

/**
 * 聊天控制器。
 *
 * 关键前提：userId 在 sys_user / sys_seller / sys_admin 三张表里各自自增，
 * 同一个数字可能同时是「买家 A」和「商家 B」。因此所有会话查询都必须用
 * userId + role 双条件定位一个人，只比 userId 会把两个人的消息混在一起。
 *
 * role 取值：0-买家 1-商家 2-管理员（见 Chat.ROLE_BUYER / ROLE_SELLER / ROLE_ADMIN）。
 */
@Slf4j
@RestController
@RequestMapping("/chat")
public class ChatController {

    @Resource
    private IChatService chatService;

    @Resource
    private IUserService userService;

    @Resource
    private ISellerService sellerService;

    @Resource
    private IAdminService adminService;

    /* ===================== 会话写操作 ===================== */

    /**
     * 发送消息。
     * fromUserId / fromUserRole 一律以登录态为准，前端传了也会被覆盖，防止伪造发送人；
     * toUserId + toUserRole 由前端提供（买家找商家时 toRole=1）。
     */
    @PostMapping
    public Result save(@RequestBody Chat chat) {
        Account me = TokenUtils.getCurrentUser();
        if (me == null) {
            return Result.error("401", "未登录");
        }
        if (chat.getToUserId() == null) {
            return Result.error("605", "接收人不能为空");
        }
        if (chat.getToUserRole() == null) {
            return Result.error("605", "接收人身份不能为空（0-买家 1-商家 2-管理员）");
        }
        if (Objects.equals(chat.getToUserId(), me.getId()) && chat.getToUserRole() == Chat.codeOf(me.getRole())) {
            return Result.error("605", "不能给自己发消息");
        }

        int myRole = Chat.codeOf(me.getRole());
        chat.setFromUserId(me.getId());
        chat.setFromUserRole(myRole);

        if (StrUtil.isBlank(chat.getType())) {
            chat.setType("text");
        }
        if (chat.getIsRead() == null) {
            chat.setIsRead(false);
        }
        if (chat.getTime() == null) {
            chat.setTime(LocalDateTime.now());
        }

        if (chat.getId() == null) {
            chatService.save(chat);
        } else {
            Chat old = chatService.getById(chat.getId());
            if (!isMine(old, me)) {
                return Result.error("605", "只能修改自己发出的消息");
            }
            chatService.updateById(chat);
        }
        log.info("聊天消息已保存 id={}, from={}:{}, to={}:{}", chat.getId(),
                chat.getFromUserId(), chat.getFromUserRole(), chat.getToUserId(), chat.getToUserRole());
        return Result.success(chat);
    }

    /**
     * 清空未读：把「对方发给我的、当前会话」的消息置为已读。
     *
     * 兼容旧参数：前端只传 fromUserId / toUserId 时，后端自动按当前登录人判断谁是我、谁是对方；
     * role 缺省按 0（买家）处理。推荐显式传 fromRole / toRole，否则同号的买卖家会判断不准。
     */
    @GetMapping("/clear")
    public Result clear(@RequestParam Integer fromUserId,
            @RequestParam(required = false) Integer fromRole,
            @RequestParam Integer toUserId,
            @RequestParam(required = false) Integer toRole) {

        Account me = TokenUtils.getCurrentUser();
        Integer[] other = otherSide(me, fromUserId, fromRole, toUserId, toRole);
        if (other == null) {
            return Result.error("605", "无权操作该会话");
        }

        LambdaQueryWrapper<Chat> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Chat::getFromUserId, other[0]);
        queryWrapper.eq(Chat::getFromUserRole, other[1]);
        queryWrapper.eq(Chat::getToUserId, me.getId());
        queryWrapper.eq(Chat::getToUserRole, Chat.codeOf(me.getRole()));
        queryWrapper.eq(Chat::getIsRead, false);

        List<Chat> list = chatService.list(queryWrapper);
        if (CollectionUtil.isNotEmpty(list)) {
            list.forEach(item -> item.setIsRead(true));
            chatService.updateBatchById(list);
        }
        return Result.success();
    }

    /* ===================== 会话读操作 ===================== */

    /**
     * 两人的聊天记录（双向合并，按时间正序）。
     * 同样支持只传两个 id 的旧用法，role 缺省 0。
     */
    @GetMapping("/messagehistory")
    public Result messages(@RequestParam Integer fromUserId,
            @RequestParam(required = false) Integer fromRole,
            @RequestParam Integer toUserId,
            @RequestParam(required = false) Integer toRole) {

        Account me = TokenUtils.getCurrentUser();
        Integer[] other = otherSide(me, fromUserId, fromRole, toUserId, toRole);
        if (other == null) {
            return Result.error("605", "无权查看该会话");
        }

        Integer myId = me.getId();
        int myRole = Chat.codeOf(me.getRole());
        Integer otherId = other[0];
        Integer otherRole = other[1];

        LambdaQueryWrapper<Chat> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w
                .and(i -> i.eq(Chat::getFromUserId, myId).eq(Chat::getFromUserRole, myRole)
                        .eq(Chat::getToUserId, otherId).eq(Chat::getToUserRole, otherRole))
                .or(i -> i.eq(Chat::getFromUserId, otherId).eq(Chat::getFromUserRole, otherRole)
                        .eq(Chat::getToUserId, myId).eq(Chat::getToUserRole, myRole)))
                .orderByAsc(Chat::getTime)
                .orderByAsc(Chat::getId);

        return Result.success(chatService.list(wrapper));
    }

    /**
     * 我的会话联系人列表。
     * 返回 [{id, role, nickname, avatarUrl, count(未读), online}]，
     * 昵称头像按对方 role 去对应表取，买家 id=1 与商家 id=1 不会串。
     */
    @GetMapping("/user")
    public Result users() {
        Account me = TokenUtils.getCurrentUser();
        if (me == null) {
            return Result.error("401", "未登录");
        }
        Integer myId = me.getId();
        int myRole = Chat.codeOf(me.getRole());

        LambdaQueryWrapper<Chat> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w
                .and(i -> i.eq(Chat::getFromUserId, myId).eq(Chat::getFromUserRole, myRole))
                .or(i -> i.eq(Chat::getToUserId, myId).eq(Chat::getToUserRole, myRole)))
                .orderByDesc(Chat::getTime);
        List<Chat> chatList = chatService.list(wrapper);

        if (CollectionUtil.isEmpty(chatList)) {
            return Result.success(new ArrayList<>());
        }

        // 每个对方发给我、还没读的条数
        Map<String, Long> unreadMap = chatList.stream()
                .filter(item -> Objects.equals(item.getToUserId(), myId)
                        && Objects.equals(item.getToUserRole(), myRole)
                        && !Boolean.TRUE.equals(item.getIsRead()))
                .collect(Collectors.groupingBy(
                        item -> Chat.keyOf(item.getFromUserId(), item.getFromUserRole()),
                        LinkedHashMap::new,
                        Collectors.counting()));

        // 和我说过话的人（id+role 去重，保持最近会话在前）
        Set<String> keys = new LinkedHashSet<>();
        for (Chat chat : chatList) {
            keys.add(Chat.keyOf(chat.getFromUserId(), chat.getFromUserRole()));
            keys.add(Chat.keyOf(chat.getToUserId(), chat.getToUserRole()));
        }
        keys.remove(Chat.keyOf(myId, myRole));

        if (keys.isEmpty()) {
            return Result.success(new ArrayList<>());
        }

        JSONArray array = new JSONArray();
        for (String key : keys) {
            int colon = key.indexOf(':');
            int role = Integer.parseInt(key.substring(0, colon));
            int id = Integer.parseInt(key.substring(colon + 1));
            array.add(contact(id, role, unreadMap.getOrDefault(key, 0L)));
        }
        return Result.success(array);
    }

    /** 单个联系人资料，需带 role 才能区分同号的人 */
    @GetMapping("/user/{id}")
    public Result user(@PathVariable Integer id,
            @RequestParam(defaultValue = "0") Integer role) {
        return Result.success(contact(id, role, 0L));
    }

    @GetMapping
    public Result findAll() {
        Account me = TokenUtils.getCurrentUser();
        if (me == null) {
            return Result.error("401", "未登录");
        }
        Integer myId = me.getId();
        int myRole = Chat.codeOf(me.getRole());

        LambdaQueryWrapper<Chat> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w
                .and(i -> i.eq(Chat::getFromUserId, myId).eq(Chat::getFromUserRole, myRole))
                .or(i -> i.eq(Chat::getToUserId, myId).eq(Chat::getToUserRole, myRole)))
                .orderByDesc(Chat::getId);
        return Result.success(chatService.list(wrapper));
    }

    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {
        Chat chat = chatService.getById(id);
        if (chat == null) {
            return Result.error("605", "消息不存在");
        }
        if (!isMine(chat, TokenUtils.getCurrentUser())) {
            return Result.error("605", "无权查看该消息");
        }
        return Result.success(chat);
    }

    /** 消息分页：只查与我有关的消息，可按内容关键字过滤 */
    @GetMapping("/page")
    public Result findPage(@RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(defaultValue = "") String keyword) {

        Account me = TokenUtils.getCurrentUser();
        if (me == null) {
            return Result.error("401", "未登录");
        }
        Integer myId = me.getId();
        int myRole = Chat.codeOf(me.getRole());

        LambdaQueryWrapper<Chat> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.and(w -> w
                .and(i -> i.eq(Chat::getFromUserId, myId).eq(Chat::getFromUserRole, myRole))
                .or(i -> i.eq(Chat::getToUserId, myId).eq(Chat::getToUserRole, myRole)));

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Chat::getText, keyword);
        }
        queryWrapper.orderByDesc(Chat::getId);

        return Result.success(chatService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

    /* ===================== 删除 ===================== */

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        Chat chat = chatService.getById(id);
        if (chat == null) {
            return Result.error("605", "消息不存在");
        }
        if (!isMine(chat, TokenUtils.getCurrentUser())) {
            return Result.error("605", "无权删除该消息");
        }
        return Result.success(chatService.removeById(id));
    }

    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        Account me = TokenUtils.getCurrentUser();
        if (me == null || CollectionUtil.isEmpty(ids)) {
            return Result.success(false);
        }
        Integer myId = me.getId();
        int myRole = Chat.codeOf(me.getRole());

        LambdaQueryWrapper<Chat> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Chat::getId, ids)
                .and(w -> w
                        .and(i -> i.eq(Chat::getFromUserId, myId).eq(Chat::getFromUserRole, myRole))
                        .or(i -> i.eq(Chat::getToUserId, myId).eq(Chat::getToUserRole, myRole)));

        List<Integer> myIds = chatService.list(wrapper).stream()
                .map(Chat::getId)
                .collect(Collectors.toList());
        if (CollectionUtil.isEmpty(myIds)) {
            return Result.success(false);
        }
        return Result.success(chatService.removeByIds(myIds));
    }

    /* ===================== 内部工具 ===================== */

    /** 这条消息是否与我有关（我发的或发给我的，且身份一致） */
    private boolean isMine(Chat chat, Account me) {
        if (chat == null || me == null) {
            return false;
        }
        int myRole = Chat.codeOf(me.getRole());
        boolean asSender = Objects.equals(chat.getFromUserId(), me.getId())
                && Objects.equals(chat.getFromUserRole(), myRole);
        boolean asReceiver = Objects.equals(chat.getToUserId(), me.getId())
                && Objects.equals(chat.getToUserRole(), myRole);
        return asSender || asReceiver;
    }

    /**
     * 从「from/to 两个 id + 可选 role」里判断出会话的另一方，返回 [id, role]。
     * 只传两个 id 的旧用法下 role 缺省 0；两个 id 都不是当前登录人则返回 null（拒绝越权）。
     */
    private Integer[] otherSide(Account me, Integer fromUserId, Integer fromRole,
            Integer toUserId, Integer toRole) {
        if (me == null) {
            return null;
        }
        Integer myId = me.getId();
        int myRole = Chat.codeOf(me.getRole());
        Integer fRole = fromRole == null ? Chat.ROLE_BUYER : fromRole;
        Integer tRole = toRole == null ? Chat.ROLE_BUYER : toRole;

        if (Objects.equals(fromUserId, myId) && Objects.equals(fRole, myRole)) {
            return new Integer[] { toUserId, tRole };
        }
        if (Objects.equals(toUserId, myId) && Objects.equals(tRole, myRole)) {
            return new Integer[] { fromUserId, fRole };
        }
        // 兼容：只传了 id、没传 role，且 id 与当前登录人一致
        if (Objects.equals(fromUserId, myId) && fromRole == null) {
            return new Integer[] { toUserId, tRole };
        }
        if (Objects.equals(toUserId, myId) && toRole == null) {
            return new Integer[] { fromUserId, fRole };
        }
        return null;
    }

    /** 组装联系人资料，按 role 去对应账号表取昵称头像 */
    private JSONObject contact(Integer id, Integer role, long count) {
        Account account = null;
        int r = role == null ? Chat.ROLE_BUYER : role;
        switch (r) {
            case Chat.ROLE_SELLER:
                account = sellerService.getById(id);
                break;
            case Chat.ROLE_ADMIN:
                account = adminService.getById(id);
                break;
            default:
                account = userService.getById(id);
                break;
        }

        JSONObject object = new JSONObject();
        object.set("id", id);
        object.set("role", r);
        object.set("nickname", account == null ? "已注销用户" : account.getNickname());
        object.set("avatarUrl", account == null ? null : account.getAvatarUrl());
        object.set("count", count);
        object.set("online", WebSocketServer.isOnline(r, id));
        return object;
    }
}
