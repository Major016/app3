package cn.caijiajia.themis.domain.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * The type Law sftp push config.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawSftpPushConfig {
    private String emailTrigger = "SUPPLIER_SEND_FILE";
    private String emailExchange = "collection.exechange.supplierSendFile";
    private String defaultId = "0000-0000-0000-0000";
    private String caseInfoPrefix = "案件明细";
    private String repayInfoPrefix = "还款明细";
    private String caseZipPrefix = "案件材料";
    private String evidenceZipPrefix = "证据材料";
    /**
     * 证据材料文件分组
     */
    private int evidenceZipFileBatchSize = 1;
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
