package cn.caijiajia.collectionchannel.infrastructure.dto;

import lombok.Data;

/**
 * BPO离线数据上传解析与入库窗口期
 *
 * @author shijianpeng
 */
@Data
public class BpoUploadConfig {
    /**
     * 开始时间
     */
    private String uploadStartTime;
    /**
     * 结束时间
     */
    private String uploadEndTime;
}
