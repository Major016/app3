package cn.caijiajia.collectionmeasure.application.job.context.impl;

import cn.caijiajia.collectionmeasure.application.job.context.JobContext;
import lombok.*;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 统计数
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CountNumContext extends JobContext {
    private static final long serialVersionUID = 3114283122658914716L;
    /**
     * 【atmoic】当前分片处理数据成功数量
     */
    private AtomicInteger successAtomicNum;
    /**
     * 【atmoic】当前分片处理数据失败数量
     */
    private AtomicInteger failedAtomicNum;

    public void addSuccessNum(Integer num) {
        if (this.successAtomicNum == null) {
            this.successAtomicNum = new AtomicInteger();
        }
        this.successAtomicNum.addAndGet(num);
    }

    public void addFailedNum(Integer num) {
        if (this.failedAtomicNum == null) {
            this.failedAtomicNum = new AtomicInteger();
        }
        this.failedAtomicNum.addAndGet(num);
    }

    public void incrementSuccess() {
        if (this.successAtomicNum == null) {
            this.successAtomicNum = new AtomicInteger();
        }
        this.successAtomicNum.getAndIncrement();
    }

    public void incrementFailed() {
        if (this.failedAtomicNum == null) {
            this.failedAtomicNum = new AtomicInteger();
        }
        this.failedAtomicNum.getAndIncrement();
    }
}
