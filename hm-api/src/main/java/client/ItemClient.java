package client;

import client.fallback.ItemClientFallback;
import com.hmall.common.utils.BeanUtils;
import domain.dto.ItemDTO;
import domain.dto.OrderDetailDTO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;

@FeignClient(value = "hm-item",fallbackFactory = ItemClientFallback.class)
public interface ItemClient {

    @GetMapping("items")
    List<ItemDTO> queryItemsByIds(@RequestParam("ids")Collection<Long> ids);

    @PutMapping("items/stock/deduct")
    void deductStock(@RequestBody List<OrderDetailDTO> items);

    @PutMapping("items/stock/restore")
    boolean restoreStock(@RequestBody List<OrderDetailDTO> detailDTOS);

    @ApiOperation("根据id查询商品")
    @GetMapping("{id}")
    ItemDTO queryItemById(@PathVariable("id") Long id);
}
