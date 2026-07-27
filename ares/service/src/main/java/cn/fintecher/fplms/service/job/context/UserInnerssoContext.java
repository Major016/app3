package cn.fintecher.fplms.service.job.context;

import lombok.Data;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 北森Context
 *
 * @author shijianpeng
 */
@Data
public class UserInnerssoContext {
    /**
     * 发送离职消息人数
     */
    private AtomicInteger resignNum;
    /**
     * 发送入职消息人数
     */
    private AtomicInteger entryNum;

    public void defaultValue() {
        resignNum = new AtomicInteger(0);
        entryNum = new AtomicInteger(0);
    }
}
