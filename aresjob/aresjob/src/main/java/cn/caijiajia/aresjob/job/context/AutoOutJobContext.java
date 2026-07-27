package cn.caijiajia.aresjob.job.context;

import lombok.Data;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: AutoOutJobContext
 *
 * @author: feiyang.duan
 * @date: 2022/11/11 2:43 PM
 * @description: 自动委外job上下文
 */
@Data
public class AutoOutJobContext extends CollectionContext {
    private AtomicInteger successNum = new AtomicInteger(0);
    private AtomicInteger failedNum = new AtomicInteger(0);
}
