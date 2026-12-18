package com.example.fusionsystem.service.command;

import com.example.fusionsystem.enity.OrderLog;
import com.example.fusionsystem.exception.ServiceException;
import com.example.fusionsystem.service.IOrderLogService;
import com.example.fusionsystem.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class OrderCommandInvoker {

    @Resource
    private IOrderLogService orderLogService;

    @Resource
    private OrderCommandFactory commandFactory;

    /** 执行命令并记账，两步在同一个事务里成败一致 */
    @Transactional(rollbackFor = Exception.class)
    public OrderLog execute(OrderCommand command) {
        command.execute();

        OrderLog log = new OrderLog();
        log.setOrderId(command.orderId());
        log.setOrderNo(command.orderNo());
        log.setAction(command.action());
        log.setActionName(command.actionName());
        log.setBeforeStatus(command.beforeStatus());
        log.setAfterStatus(command.afterStatus());
        log.setOperatorId(command.operatorId());
        log.setOperatorRole(command.operatorRole());
        log.setRemark(command.remark());
        log.setUndone(false);
        log.setCreateTime(LocalDateTime.now());
        orderLogService.save(log);
        return log;
    }

    /** 撤销：校验 → 重建命令 → 反向执行 → 标记 + 追加日志 */
    @Transactional(rollbackFor = Exception.class)
    public OrderLog undo(Integer logId) {
        OrderLog log = orderLogService.getById(logId);
        if (log == null) {
            throw new ServiceException("605", "操作记录不存在");
        }
        if (Boolean.TRUE.equals(log.getUndone())) {
            throw new ServiceException("605", "该操作已经撤销过了");
        }

        // 只能撤最近一步，否则会出现「跳过中间状态」的脏数据
        OrderLog last = orderLogService.getLastActive(log.getOrderId());
        if (last == null || !last.getId().equals(logId)) {
            throw new ServiceException("605", "只能撤销该订单最近一次操作");
        }

        OrderCommand command = commandFactory.createFromLog(log);
        command.undo();   // 内部会把当前状态和 afterStatus 对齐校验，对不上直接抛异常回滚

        log.setUndone(true);
        orderLogService.updateById(log);

        OrderLog undoLog = new OrderLog();
        undoLog.setOrderId(log.getOrderId());
        undoLog.setOrderNo(log.getOrderNo());
        undoLog.setAction("UNDO_" + log.getAction());
        undoLog.setActionName("撤销「" + log.getActionName() + "」");
        undoLog.setBeforeStatus(log.getAfterStatus());
        undoLog.setAfterStatus(log.getBeforeStatus());
        undoLog.setOperatorId(TokenUtils.getCurrentUser().getId());
        undoLog.setOperatorRole(TokenUtils.getCurrentUser().getRole().name());
        undoLog.setRemark("撤销日志 #" + log.getId());
        undoLog.setUndone(true);   // 撤销日志本身不可再被撤销
        undoLog.setCreateTime(LocalDateTime.now());
        orderLogService.save(undoLog);

        return undoLog;
    }
}
