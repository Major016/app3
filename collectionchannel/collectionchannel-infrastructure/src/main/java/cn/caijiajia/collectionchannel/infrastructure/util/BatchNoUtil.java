package cn.caijiajia.collectionchannel.infrastructure.util;

import java.util.Date;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: BatchNoUtil
 *
 * @description: 批次号工具类
 */
public class BatchNoUtil {

    /**
     * 获取简易版本批次号
     *
     * @param date the date
     * @return 批次号 simple batch no
     */
    public static String getSimpleBatchNo(Date date) {
        return DateUtils.convert2Str(date, DateUtils.YMD) + "001";
    }
}
