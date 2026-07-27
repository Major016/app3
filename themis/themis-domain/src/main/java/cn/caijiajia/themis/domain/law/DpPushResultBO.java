package cn.caijiajia.themis.domain.law;

import lombok.Data;

import java.io.Serializable;

/**
 * DpPushResultBo
 *
 * @author shijianpeng
 */
@Data
public class DpPushResultBO implements Serializable {
    private static final long serialVersionUID = 8700052021060849730L;
    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 批次状态
     */
    private String batchStatus;
    /**
     * 批次数量
     */
    private String completeCount;

    /**
     * 产出表标识
     */
    private String tableId;
}