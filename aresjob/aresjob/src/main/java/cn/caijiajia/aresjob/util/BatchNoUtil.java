package cn.caijiajia.aresjob.util;

import java.time.LocalDate;
import java.util.Date;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: BatchNoUtil
 *
 * @author: feiyang.duan
 * @date: 2022/11/4 2:48 PM
 * @description: 批次号工具类
 */
public class BatchNoUtil {

    /**
     * 获取简易版本批次号
     *
     * @return 批次号
     */
    public static String getSimpleBatchNo() {
        return DateUtil.convert2Str(new Date(), DateUtil.YMD) + "001";
    }

    /**
     * T-1日批次号
     * @return
     */
    public static String getBatchNo() {
        return DateUtil.convert2Str(DateUtil.addDays(new Date(), -1), DateUtil.YMD) + "001";
    }

    /**
     * 根据批次号获取DP分区
     *
     * @param batchNo 批次号
     * @return String ds
     */
    public static String getDsByBatchNo(String batchNo) {
        return DateUtil.UUUUMMDD_FORMATTER_STRICT.format(
                LocalDate.parse(batchNo.substring(0, batchNo.length() - 3), DateUtil.UUUUMMDD_FORMATTER_STRICT)
                        .minusDays(1)
        );
    }
}
