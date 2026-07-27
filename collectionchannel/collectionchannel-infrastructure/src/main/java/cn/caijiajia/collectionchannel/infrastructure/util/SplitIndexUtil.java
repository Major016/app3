package cn.caijiajia.collectionchannel.infrastructure.util;

import java.util.*;

/**
 * 索引拆分工具类
 */
public class SplitIndexUtil {

    /**
     * 将集合按指定数量进行分组
     *
     * @param <T>      the type parameter
     * @param list     数据集合
     * @param quantity 分组数量
     * @return 分组结果 注意：quantity=0则不分组 这里千万别改，有的业务逻辑是需要不拆分list
     */
    public static <T> List<List<T>> groupListByQuantity(List<T> list, int quantity) {

        if (list == null || list.isEmpty()) {
            return null;
        }
        if(quantity == 0){
            return Collections.singletonList(list);
        }
        if (quantity < 0) {
            // new IllegalArgumentException("错误的分组数");
            throw new IllegalArgumentException("错误的分组数");
        }
        List<List<T>> wrapList = new ArrayList<List<T>>();
        int count = 0;
        while (count < list.size()) {
            wrapList.add(new ArrayList<T>(list.subList(count, (count + quantity) > list.size() ? list.size() : count + quantity)));
            count += quantity;
        }
        return wrapList;
    }

    /**
     * 根据最小，最大索引按照num拆分放入map中
     *
     * @param startIndex the start index
     * @param endIndex   the end index
     * @param num        the num
     * @return index
     */
    public static Map<Integer, String> getIndex(long startIndex, long endIndex, Integer num) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        long tempIndex;
        Map<Integer, String> map = new HashMap<>();
        while (true) {
            tempIndex = startIndex + (long) (i + 1) * num;
            if (tempIndex < endIndex) {
                sb.append(startIndex + (long) i * num).append(",").append(tempIndex);
                map.put(i, sb.toString());
                sb.setLength(0);
                ++i;
            } else {
                sb.append(startIndex + (long) i * num).append(",").append(endIndex + 1);
                map.put(i, sb.toString());
                ++i;
                break;
            }
        }
        return map;
    }
}
