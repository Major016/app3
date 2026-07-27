package cn.caijiajia.themis.domain.config;

import lombok.Data;

import java.io.Serializable;

/**
 * AssetSftpPushConfig
 *
 * @author shijianpeng
 */
@Data
public class AssetSftpPushConfig implements Serializable {
    private static final long serialVersionUID = -7898076122094953006L;
    // sftp推送邮件配置
    /**
     * trigger
     */
    private String emailTrigger = "SUPPLIER_SEND_FILE";
    /**
     * exchange
     */
    private String emailExchange = "collection.exechange.supplierSendFile";
    /**
     * 默认Id
     */
    private String defaultId = "0000-0000-0000-0000";
    // sftp文件名称前缀
    /**
     * 案件信息文件名称前缀
     */
    private String caseInfoFileNamePrefix = "案件明细";
    /**
     * 还款信息文件名称前缀
     */
    private String repayInfoFileNamePrefix = "还款明细";
    /**
     * 案件(案件、还款)Zip文件名称前缀
     */
    private String caseZipFileNamePrefix = "案件材料";
    /**
     * 证据材料Zip文件名称前缀
     */
    private String evidenceZipFileNamePrefix = "证据材料";
    /**
     * 案件(案件、还款)材料文件分包大小
     */
    private Integer caseZipFileBatchSize = 1;
    /**
     * 证据材料文件分包大小
     */
    private Integer evidenceZipFileBatchSize = 1;
    /**
     * 证据材料文件下载ForkJoinPool的池子大小（n*Cpu核心数）
     */
    private Integer evidenceDownloadCpuCoreMultiple = 2;
    /**
     * 压缩和Sftp上传最大重试次数
     */
    private Integer retryTimes = 3;
    /**
     * 压缩和Sftp上传重试间隔(单位:S)
     */
    private Integer retryInterval = 60;
}