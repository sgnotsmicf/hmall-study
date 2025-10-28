package com.hmall.item.config;

import cn.hutool.json.JSONUtil;
import com.github.benmanes.caffeine.cache.Cache;
import com.hmall.item.domain.po.Item;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import top.javatool.canal.client.annotation.CanalTable;
import top.javatool.canal.client.handler.EntryHandler;

/**
 * @Author: lixiang
 * @CreateDate: 2025/10/13 15:02
 * @Version: 1.0
 * @Description:
 */
@Component
@CanalTable("item")
@Slf4j
public class ItemHandler implements EntryHandler<Item> {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private Cache<Long,Item> itemCache;

    @Override
    public void insert(Item item) {
        log.info("Canal成功监听，正在进行添加数据到本地jvm缓存和redis的操作");
        itemCache.put(item.getId(), item);
        stringRedisTemplate.opsForValue().set("items:id:" + item.getId(), JSONUtil.toJsonStr(item));
    }

    @Override
    public void update(Item before, Item after) {
        log.info("Canal成功监听，正在进行修改数据到本地jvm缓存和redis的操作");
        itemCache.put(after.getId(), after);
        stringRedisTemplate.opsForValue().set("items:id:" + after.getId(), JSONUtil.toJsonStr(after));
    }


    @Override
    public void delete(Item item) {
        log.info("Canal成功监听，正在进行修改删除数据到本地jvm缓存和redis的操作");
        itemCache.invalidate(item.getId());
        stringRedisTemplate.delete("items:id:" + item.getId());
    }
}
