package client.fallback;

import client.ItemClient;
import com.hmall.common.exception.BizIllegalException;
import com.hmall.common.utils.CollUtils;
import domain.dto.ItemDTO;
import domain.dto.OrderDetailDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;

import java.util.Collection;
import java.util.List;

/**
 * @Auther: sgnxotsmicf
 * @Date: 2025/8/8 18:54
 * @Description:
 */

@Slf4j
public class ItemClientFallback implements FallbackFactory<ItemClient> {
    @Override
    public ItemClient create(Throwable cause) {
        return new ItemClient() {

            @Override
            public List<ItemDTO> queryItemsByIds(Collection<Long> ids) {
                log.error("远程调用ItemClient#queryItemByIds方法出现异常，参数：{}", ids, cause);
                // 查询购物车允许失败，查询失败，返回空集合
                return CollUtils.emptyList();
            }

            @Override
            public void deductStock(List<OrderDetailDTO> items) {
                // 库存扣减业务需要触发事务回滚，查询失败，抛出异常
                throw new BizIllegalException(cause);
            }

            @Override
            public boolean restoreStock(List<OrderDetailDTO> detailDTOS) {
                log.debug("默认逻辑，恢复失败");
                return false;
            }

            @Override
            public ItemDTO queryItemById(Long id) {
                return new ItemDTO();
            }
        };
    }
}