package cn.caijiajia.collection.bo;

import cn.caijiajia.collection.bo.sftp.CuijiSftpServer;
import cn.caijiajia.collection.util.SFTPUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author xiongzixuan.
 * @date 2021/7/26.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityInspectionPushBo {


    /**
     * 拉取数据的指定时间
     */
    private Date assignDate;

    /**
     * 拉取数据的开始时间
     */
    private Date beginDate;

    /**
     * 拉取数据的结束时间
     */
    private Date endDate;

    /**
     * 补偿数据的开始时间
     */
    private Date beginComplementDate;

    /**
     * 补偿数据的结束时间
     */
    private Date endComplementDate;

    /**
     * sftp账号
     */
    private SFTPUtil sftpUtil;

    /**
     * 推送录音文件质检的文件目录
     */
    private String directory;

    /**
     * 压缩包数量
     */
    private int zipCount;

    /**
     * 分页量
     */
    private int pageSize;

    /**
     * 录音来源类型
     */
    private String callRecordsType;

    /**
     * 录音上传明细的批次号
     */
    private String qaBatchNo;

    /**
     * 推送sftp账号
     */
    private CuijiSftpServer.SftpAccount sftpAccount;

    /**
     * 原始录音处理标识
     */
    boolean uploadData;

    /**
     * 清理数据标识
     */
    boolean clearData;

    /**
     * 补偿标识
     */
    boolean complement;
}
