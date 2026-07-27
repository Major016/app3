package cn.caijiajia.aresplus.dto.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 号码策略保存redisBO
 *
 * @author qiumingli3368
 */
@Data
public class NumStrategySaveRedisDTO implements Serializable {
    private static final long serialVersionUID = -739150193353370926L;
    /**
     * 当前执行结果
     */
    private String nowResult;

    /**
     * 当前执行业务流水号 其实是流水号前缀
     */
    private String nowBizSerial;
}
