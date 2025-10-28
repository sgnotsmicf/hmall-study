package com.hmall.search.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmall.common.utils.BeanUtils;
import com.hmall.search.domain.po.Item;
import com.hmall.search.mapper.SearchMapper;
import com.hmall.search.service.SearchService;
import domain.dto.ItemDTO;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * @Author: lixiang
 * @CreateDate: 2025/8/21 16:40
 * @Version: 1.0
 * @Description:
 */

@Service
public class SearchServiceImpl extends ServiceImpl<SearchMapper, Item> implements SearchService {


    @Override
    public List<ItemDTO> queryItemByIds(Collection<Long> ids) {
        return BeanUtils.copyList(listByIds(ids), ItemDTO.class);
    }
}
