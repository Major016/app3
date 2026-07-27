package cn.caijiajia.aresjob.job.context;

import lombok.Data;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: CaseDecisionResultContext
 *
 * @author: feiyang.duan
 * @date: 2022/11/7 2:02 PM
 * @description: 分案策略结果job上下文
 */
@Data
public class CaseDecisionResultContext extends CollectionContext {
    private AtomicInteger decisionSuccessNum = new AtomicInteger(0);
    private AtomicInteger decisionFailedNum = new AtomicInteger(0);
}
