package cn.caijiajia.aresjob.req;

import lombok.Data;

/**
 * asr完成
 *
 * @ClassName AsrCompletedBo
 * @Author liuyafei
 * @Date 2025/9/15 19:50
 * @Version 1.0
 */
@Data
public class AsrCompletedBo {

    /**
     * 话务流水号
     */
    private String qualitySourceKey;
    /**
     * 渠道
     */
    private String source;
}
