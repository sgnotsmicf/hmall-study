package com.hmall.trade.listen;

import client.PayClient;
import com.hmall.trade.domain.po.Order;
import com.hmall.trade.enums.MQConstants;
import com.hmall.trade.service.IOrderService;
import domain.dto.PayOrderDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * @Author: lixiang
 * @CreateDate: 2025/8/15 16:01
 * @Version: 1.0
 * @Description: 监听延迟信息，并做出反应
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class OrderDelayMessageListener {

    private final PayClient payClient;

    private final IOrderService orderService;

    //TODO:delayed = "true"一定不要忘了
    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = MQConstants.DELAY_ORDER_QUEUE_NAME),
            exchange = @Exchange(name = MQConstants.DELAY_EXCHANGE_NAME, delayed = "true"),
            key = MQConstants.DELAY_ORDER_KEY
    ))
    public void listen(Long orderId) {
        //到这里后，延迟时间已到
        //1.如果订单为已支付或不存在，直接返回
        Order order = orderService.getById(orderId);
        if (order == null || order.getStatus() != 1){
            return;
        }
        //2.如果订单为未支付，但是支付单显示已支付，则更新订单支付状态为已支付2，并返回
        PayOrderDTO payOrder = payClient.queryPayOrderByBizOrderNo(orderId);
        if (payOrder != null && payOrder.getStatus() == 3){
            orderService.markOrderPaySuccess(orderId);
            return;
        }
        //3. 如果订单和支付单都为未支付，则真正的未支付，进行取消订单操作---5、交易取消，订单关闭 |取消订单、恢复库存
        orderService.cancelOrderPayFail(orderId);
    }
}
