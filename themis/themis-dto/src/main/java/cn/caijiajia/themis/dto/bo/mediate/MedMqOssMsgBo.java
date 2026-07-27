package cn.caijiajia.themis.dto.bo.mediate;

import lombok.Data;

import java.util.Map;

/**
 *调解生成oss发送mq
 */
@Data
public class MedMqOssMsgBo {
    /**
     * 业务流水号 唯一
     */
    private String bizSerial;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 文件bucket
     */
    private String fileBucket;
    /**
     * 文件map
     */
    private Map<String,String> fileMap;
}
