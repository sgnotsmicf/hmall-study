package client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient("hm-trade")
public interface TradeClient {

    @PutMapping("orders/{orderId}")
    public void markOrderPaySuccess(@PathVariable("orderId") Long orderId);
}
