package cn.fintecher.fplms.service.utils;

import cn.hutool.core.collection.CollectionUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 内存分页工具类
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-04-27 10:19
 **/

@Slf4j
public class MemoryPaginationUtils {

    /**
     * 内存分页只使用于源数据试用期间不变的情况
     *
     * @param records  待分页的数据
     * @param pageNum  当前页码
     * @param pageSize 每页显示的条数
     * @return 分页之后的数据
     */
    public static <T> List<T> nextPageRecords(List<T> records, int pageNum, int pageSize) {
        if (CollectionUtil.isEmpty(records)) {
            return Collections.emptyList();
        }
        if (pageNum < 0 || pageSize < 0) {
            return Collections.emptyList();
        }
        log.info("内存中总记录数为[{}],当前页码为[{}],每页的条数为[{}]", records.size(), pageNum, pageSize);
        return records.stream().skip((pageNum - 1) * pageSize).limit(pageSize).collect(Collectors.toList());
    }
}
