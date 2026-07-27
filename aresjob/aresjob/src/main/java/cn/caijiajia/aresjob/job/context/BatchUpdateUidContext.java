package cn.caijiajia.aresjob.job.context;

import lombok.Data;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: BatchUpdateUidContext
 *
 * 批量更新uidjob上下文
 */
@Data
public class BatchUpdateUidContext extends CollectionContext {
    private AtomicInteger successNum = new AtomicInteger(0);
    private AtomicInteger failedNum = new AtomicInteger(0);
}
