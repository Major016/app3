package cn.caijiajia.aresjob.service.user;

import lombok.Data;

import java.io.Serializable;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 北森Context
 *
 * @author shijianpeng
 */
@Data
public class UserInnerssoContext implements Serializable {
    private static final long serialVersionUID = -3451686019735833316L;
    /**
     * 发送离职消息人数
     */
    private AtomicInteger dimissionNum;
    /**
     * 发送入职消息人数
     */
    private AtomicInteger entryNum;
}
