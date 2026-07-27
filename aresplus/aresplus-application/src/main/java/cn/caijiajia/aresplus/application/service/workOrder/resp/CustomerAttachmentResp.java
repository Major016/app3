package cn.caijiajia.aresplus.application.service.workOrder.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * The type Customer attachment resp.
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerAttachmentResp {
    /**
     * 桶名
     */
    private String bucketName;
    /**
     * 文件名
     */
    private String fileName;
    /**
     * 文件路径
     */
    private String folderName;
}
