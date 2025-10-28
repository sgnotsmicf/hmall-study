package com.hmall.search.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hmall.search.domain.po.Item;
import domain.dto.ItemDTO;

import java.util.Collection;
import java.util.List;

/**
 * @Author: lixiang
 * @CreateDate: 2025/8/21 16:17
 * @Version: 1.0
 * @Description:
 */

public interface SearchService extends IService<Item> {
    List<ItemDTO> queryItemByIds(Collection<Long> ids);
}
