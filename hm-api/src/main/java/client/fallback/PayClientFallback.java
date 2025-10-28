package client.fallback;

import client.PayClient;
import domain.dto.PayOrderDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;

/**
 * @Author: lixiang
 * @CreateDate: 2025/8/15 15:55
 * @Version: 1.0
 * @Description:
 */

@Slf4j
public class PayClientFallback implements FallbackFactory<PayClient> {

    @Override
    public PayClient create(Throwable cause) {

        return new PayClient() {
            @Override
            public PayOrderDTO queryPayOrderByBizOrderNo(Long id) {
                return null;
            }
        };
    }
}
