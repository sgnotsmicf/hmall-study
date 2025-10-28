package com.hmall.trade.listen;

import com.hmall.trade.service.IOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * @Author: lixiang
 * @CreateDate: 2025/8/13 14:42
 * @Version: 1.0
 * @Description:
 */

@Component
@RequiredArgsConstructor
public class PayStatusListener {
    private final IOrderService orderService;

    @RabbitListener(
            bindings = @QueueBinding(
                    value = @Queue(name = "trade.pay.success.queue",declare = "true"),
                    exchange = @Exchange(name = "pay.direct"),
                    key = {"pay.success","pay.fail"}
            )
    )
    public void listenPayStatus(Long orderId) {
        orderService.markOrderPaySuccess(orderId);
    }

}
