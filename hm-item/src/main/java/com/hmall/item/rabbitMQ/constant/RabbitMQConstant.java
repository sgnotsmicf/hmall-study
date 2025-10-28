package com.hmall.item.rabbitMQ.constant;

/**
 * @Author: lixiang
 * @CreateDate: 2025/8/21 17:27
 * @Version: 1.0
 * @Description:
 */

public interface RabbitMQConstant {

    String SEARCH_DIRECT_EXCHANGE = "search.direct";
    String SEARCH_ITEM_INDEX_QUEUE = "search.item.index.queue";
    String SEARCH_ITEM_DELETE_QUEUE = "search.item.delete.queue";
    String SEARCH_ITEM_UPDATE_QUEUE = "search.item.update.queue";
    String SEARCH_ITEM_STATUS_QUEUE = "search.item.status.queue";
    String ITEM_INDEX_KEY = "item.index";
    String ITEM_DELETE_KEY = "item.delete";
    String ITEM_UPDATE_KEY = "item.update";
    String ITEM_STATUS_KEY = "item.status";
}
