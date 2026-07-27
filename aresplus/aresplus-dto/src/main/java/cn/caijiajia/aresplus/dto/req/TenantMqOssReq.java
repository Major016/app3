package cn.caijiajia.aresplus.dto.req;

import lombok.Data;

import java.util.Map;

/**
 * oss
 */
@Data
public class TenantMqOssReq {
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
