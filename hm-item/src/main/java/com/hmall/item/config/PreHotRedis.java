package com.hmall.item.config;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hmall.item.domain.po.Item;
import com.hmall.item.service.IItemService;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Author: lixiang
 * @CreateDate: 2025/10/12 15:52
 * @Version: 1.0
 * @Description:
 */
@Component
public class PreHotRedis implements InitializingBean {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private IItemService itemService;

    @Override
    public void afterPropertiesSet() throws Exception {
        //放入前100条商品数据进入redis中
        List<Item> records = itemService.page(new Page<>(1, 100)).getRecords();
        for (Item record : records) {
            stringRedisTemplate.opsForValue().set("items:id:"+record.getId(), JSONUtil.toJsonStr(record));
        }
    }
}
