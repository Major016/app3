package cn.caijiajia.collectioncore.domain.context.aidecision;

import cn.caijiajia.collectioncore.domain.config.aidecision.DpOssConfig;
import lombok.Data;

import java.io.Serializable;

/**
 * DataPhin OSS 读取上下文
 * <p>
 * 封装从 DataPhin OSS 读取案件数据所需的全部上下文信息。
 * 参考 themis DpOssContext 模式。
 * </p>
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
@Data
public class DpOssContext implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 分区日期（格式 yyyyMMdd，如 "20260519"）
     */
    private String ds;

    /**
     * 批次号（格式 yyyyMMdd001，如 "20260519001"）
     */
    private String batchNo;

    /**
     * 推送完成标识表（flag 表）配置
     */
    private DpOssConfig.DpTableConfig flagTable;

    /**
     * 案件数据表配置
     */
    private DpOssConfig.DpTableConfig dataTable;

    /**
     * 分片总数
     */
    private Integer shardingTotal;

    /**
     * 当前分片序号
     */
    private Integer shardingItem;

    /**
     * 当前分片处理的数据条数
     */
    private Integer currentShardingDataNum = 0;

    /**
     * 处理成功的数据条数
     */
    private Integer successDataNum = 0;

    /**
     * 处理失败的数据条数
     */
    private Integer failedDataNum = 0;
}
