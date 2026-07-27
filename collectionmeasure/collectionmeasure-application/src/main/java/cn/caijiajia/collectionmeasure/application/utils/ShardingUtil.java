package cn.caijiajia.collectionmeasure.application.utils;

import java.util.ArrayList;
import java.util.List;

/**
 * 分片工具
 *
 * @author shijianpeng
 */
public class ShardingUtil {

    /**
     * 根据分片，对数据进行分片
     *
     * @param allList       所有数据
     * @param shardingTotal 分片总片
     * @param shardingItem  当前分片
     * @return List<OSSObjectSummary> 当前分片跑的数据
     */
    public static <T> List<T> getCurrentShardingData(List<T> allList,
                                                     Integer shardingTotal,
                                                     Integer shardingItem) {
        // 当前分片跑的数据
        List<T> currentShardingList = new ArrayList<>(allList.size() / shardingTotal);
        // 遍历所有数据
        for (int i = 0; i < allList.size(); i++) {
            // 分片逻辑
            if (i % shardingTotal == shardingItem) {
                currentShardingList.add(allList.get(i));
            }
        }
        return currentShardingList;
    }

}
