package com.hmall.item;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hmall.common.utils.CollUtils;
import com.hmall.item.domain.po.Item;
import com.hmall.item.domain.po.ItemDoc;
import com.hmall.item.service.IItemService;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpHost;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.get.GetRequest;
import org.elasticsearch.action.get.GetResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.lucene.search.function.CombineFunction;
import org.elasticsearch.common.text.Text;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.functionscore.FunctionScoreQueryBuilder;
import org.elasticsearch.index.query.functionscore.ScoreFunctionBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.AggregationBuilder;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightField;
import org.elasticsearch.search.sort.SortOrder;
import org.elasticsearch.xcontent.XContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * @Author: lixiang
 * @CreateDate: 2025/8/18 15:09
 * @Version: 1.0
 * @Description:
 */
@Slf4j
//@SpringBootTest(properties = "spring.profiles.active=local")
public class DocumentTest {

    private RestHighLevelClient client;
//    @Autowired
//    private IItemService itemService;
    @BeforeEach
    void setUp() {
        client = new RestHighLevelClient(RestClient.builder(new HttpHost("localhost", 9200, "http")));
    }

    //创建文档
    @Test
    void createDocument() throws IOException {
//        Item item = itemService.getById(670469);
//        ItemDoc itemDoc = BeanUtil.copyProperties(item, ItemDoc.class);
//        IndexRequest request = new IndexRequest("items").id(itemDoc.getId());
//        //准备json文档
//        request.source(JSONUtil.toJsonStr(itemDoc), XContentType.JSON);
//        client.index(request, RequestOptions.DEFAULT);
    }

    //查询文档
    @Test
    void getDocument() throws IOException {
        GetRequest request = new GetRequest("items", "670469");
        GetResponse response = client.get(request, RequestOptions.DEFAULT);
        // 3.获取响应结果中的source
        String json = response.getSourceAsString();
        ItemDoc itemDoc = JSONUtil.toBean(json, ItemDoc.class);
        System.out.println("itemDoc= " + itemDoc);
    }

    //删除文档
    @Test
    void deleteDocument() throws IOException {
        DeleteRequest request = new DeleteRequest("items", "670469");
        client.delete(request, RequestOptions.DEFAULT);
    }

    //修改文档
    /*
            在RestClient的API中，全量修改与新增的API完全一致，判断依据是ID：
        - 如果新增时，ID已经存在，则修改
        - 如果新增时，ID不存在，则新增
     */
    @Test
    void updateDocument() throws IOException {
        //局部修改：修改文档中的指定字段值
        UpdateRequest request = new UpdateRequest("items", "670469");
        request.doc(
                "price",62700,
                "commentCount",0
        );
        client.update(request, RequestOptions.DEFAULT);
    }

    //批量添加完整个items数据库的数据到es的items索引中
//    @Test
//    void batchAddDocument() throws IOException {
//        int current = 1;
//        int size = 1000;
//        while (true) {
//            Page<Item> itempage = new Page<>(current, size);
//            BulkRequest request = new BulkRequest();
//            List<Item> records = itemService.lambdaQuery().eq(Item::getStatus, 1).page(itempage).getRecords();
//            if (records == null  || records.isEmpty()) {
//                return;
//            }
//            log.info("加载第{}页数据，共{}条", current, records.size());
//            List<ItemDoc> itemDocList = BeanUtil.copyToList(records, ItemDoc.class);
//            itemDocList.forEach(itemDoc -> {
//                request.add(new IndexRequest("items").id(itemDoc.getId()).source(JSONUtil.toJsonStr(itemDoc), XContentType.JSON));
//            });
//            client.bulk(request, RequestOptions.DEFAULT);
//            current++;
//        }
//    }


    //match_all
    @Test
    void matchAllDocument() throws IOException {
        SearchRequest request = new SearchRequest("items");
        request.source().query(QueryBuilders.matchQuery("name","小米"));
        SearchResponse response = client.search(request, RequestOptions.DEFAULT);
        SearchHits hits = response.getHits();
        System.out.println("总条数：" + hits.getTotalHits().value);
        for (SearchHit hit : hits.getHits()) {
            String Json = hit.getSourceAsString();
            ItemDoc itemDoc = JSONUtil.toBean(Json, ItemDoc.class);
            System.out.println("itemDoc= " + itemDoc);
        }
    }

    //match
    @Test
    void testMatch() throws IOException {
        SearchRequest request = new SearchRequest("items");
        request.source().query(QueryBuilders.matchQuery("name", "脱脂牛奶"));
        SearchResponse response = client.search(request, RequestOptions.DEFAULT);
        handleResponse(response);
    }

    //range
    @Test
    void testRange() throws IOException {
        SearchRequest request = new SearchRequest("items");
        request.source().query(QueryBuilders.rangeQuery("price").gte(10000).lte(50000));
        SearchResponse response = client.search(request, RequestOptions.DEFAULT);
        handleResponse(response);
    }

    //term
    @Test
    void testTerm() throws IOException {
        SearchRequest request = new SearchRequest("items");
        request.source().query(QueryBuilders.termQuery("brand","华为"));
        SearchResponse response = client.search(request, RequestOptions.DEFAULT);
        handleResponse(response);
    }

    //算分查询
    @Test
    void testFunctionScore() throws IOException {
        SearchRequest request = new SearchRequest("items");
        FunctionScoreQueryBuilder functionScoreQueryBuilder =
                QueryBuilders.functionScoreQuery(
                        QueryBuilders.matchQuery("name", "手机"),
                        new FunctionScoreQueryBuilder.FilterFunctionBuilder[]
                                {
                                    new FunctionScoreQueryBuilder.FilterFunctionBuilder(
                                            QueryBuilders.termQuery("brand", "华为"),
                                    ScoreFunctionBuilders.weightFactorFunction(10))
        }).boostMode(CombineFunction.MULTIPLY);
        request.source().query(functionScoreQueryBuilder);
        SearchResponse response = client.search(request, RequestOptions.DEFAULT);
        handleResponse(response);
    }

    //复合查询--bool
    @Test
    void testBool() throws IOException {
        SearchRequest request = new SearchRequest("items");

        BoolQueryBuilder bool = QueryBuilders.boolQuery();
        bool.must(QueryBuilders.matchQuery("name","脱脂牛奶"));
        bool.filter(QueryBuilders.termQuery("brand", "德亚"));
        // 2.4.价格过滤
        bool.filter(QueryBuilders.rangeQuery("price").lte(30000));
        request.source().query(bool);
        SearchResponse response = client.search(request, RequestOptions.DEFAULT);
        handleResponse(response);
    }
    //排序和分页
    @Test
    void testPageAndOrder() throws IOException {
        int pageNum = 1;
        int pageSize = 10;
        SearchRequest request = new SearchRequest("items");
        request.source()
                .query(QueryBuilders.matchQuery("name", "脱脂牛奶"))
                .sort("price", SortOrder.ASC)
                .from(pageNum).size(pageSize);
        SearchResponse response = client.search(request, RequestOptions.DEFAULT);
        handleResponse(response);

    }

    //高亮
    @Test
    void testHighlight() throws IOException {
        SearchRequest request = new SearchRequest("items");
        request.source().query(QueryBuilders.matchQuery("name", "脱脂牛奶"));
        request.source().highlighter(
                SearchSourceBuilder.highlight()
                        .field("name")
                        .preTags("<span style='color:red'>")
                        .postTags("</span>")
        );
        SearchResponse response = client.search(request, RequestOptions.DEFAULT);
        SearchHits searchHits = response.getHits();
        // 1.获取总条数
        long total = searchHits.getTotalHits().value;
        System.out.println("共搜索到" + total + "条数据");
        // 2.遍历结果数组
        SearchHit[] hits = searchHits.getHits();
        for (SearchHit hit : hits) {
            // 3.得到_source，也就是原始json文档
            String source = hit.getSourceAsString();
            // 4.反序列化
            ItemDoc item = JSONUtil.toBean(source, ItemDoc.class);
            // 5.获取高亮结果
            Map<String, HighlightField> hfs = hit.getHighlightFields();
            if (CollUtils.isNotEmpty(hfs)) {
                // 5.1.有高亮结果，获取name的高亮结果
                HighlightField hf = hfs.get("name");
                if (hf != null) {
                    // 5.2.获取第一个高亮结果片段，就是商品名称的高亮值
                    Text[] fragments = hf.getFragments();
                    String hfName = StrUtil.join("", (Object) fragments);
                    //String hfName = hf.getFragments()[0].string();
                    item.setName(hfName);
                }
            }
            System.out.println(item);
        }
    }


    //数据聚合
    @Test
    void testAgg() throws IOException {
        // 1.创建Request
        SearchRequest request = new SearchRequest("items");
        // 2.准备请求参数
        BoolQueryBuilder bool = QueryBuilders.boolQuery()
                .filter(QueryBuilders.termQuery("category", "手机"))
                .filter(QueryBuilders.rangeQuery("price").gte(300000));
        request.source().query(bool).size(0);
        request.source().aggregation(
                AggregationBuilders.terms("brand_agg").field("brand").size(5)
        ); //terms("聚合名称").field("聚合字段")
        SearchResponse response = client.search(request, RequestOptions.DEFAULT);
        Aggregations aggregations = response.getAggregations();
        // 5.1.获取品牌聚合
        Terms brandTerms = aggregations.get("brand_agg");
        // 5.2.获取聚合中的桶
        List<? extends Terms.Bucket> buckets = brandTerms.getBuckets();
        // 5.3.遍历桶内数据
        for (Terms.Bucket bucket : buckets) {
            // 5.4.获取桶内key
            String brand = bucket.getKeyAsString();
            System.out.print("brand = " + brand);
            long count = bucket.getDocCount();
            System.out.println("; count = " + count);
        }
    }


    @AfterEach
    void tearDown() throws IOException {
        client.close();
    }
    private void handleResponse(SearchResponse response) {
        SearchHits searchHits = response.getHits();
        // 1.获取总条数
        long total = searchHits.getTotalHits().value;
        System.out.println("共搜索到" + total + "条数据");
        // 2.遍历结果数组
        SearchHit[] hits = searchHits.getHits();
        for (SearchHit hit : hits) {
            // 3.得到_source，也就是原始json文档
            String source = hit.getSourceAsString();
            // 4.反序列化并打印
            //System.out.println(hit.getHighlightFields().get("name"));
            ItemDoc item = JSONUtil.toBean(source, ItemDoc.class);
            System.out.println(item);
        }
    }
}
