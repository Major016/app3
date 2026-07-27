package cn.caijiajia.collection.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author xiongzixuan
 * @date 2021/6/8 11:08 AM
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileMoveReq {

    /**
     * oss 桶名
     */
    @NotBlank(message = "bucketName not null")
    private String bucketName;

    /**
     * oss路径
     */
    @NotBlank(message = "ossPath not null")
    private String ossPath;

    /**
     * 用户id
     */
    @NotBlank(message = "uid not null")
    private String uid;

    /**
     * 供应商的sftp账号名
     */
    @NotBlank(message = "supplierSftpUserName not null")
    private String supplierSftpUserName;


}
