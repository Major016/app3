package cn.fintecher.fplms.common.utils;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 索引拆分工具类
 */
public class SplitIndexUtil {

    /**
     * 将集合按指定数量进行分组
     *
     * @param list     数据集合
     * @param quantity 分组数量
     * @return 分组结果
     */
    public static <T> List<List<T>> groupListByQuantity(List<T> list, int quantity) {

        if (list == null || list.size() == 0) {
            return null;
        }
        if (quantity <= 0) {
            throw new CjjServerException(ErrorResponseConstant.ILLEGAL_SPIT_SIZE_CODE,
                    ErrorResponseConstant.ILLEGAL_SPIT_SIZE_MSG);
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
     * @param startIndex
     * @param endIndex
     * @param num
     * @return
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
