package cn.caijiajia.aresplus.infrastructure.pojo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 失聯修復批次表
 *
 * @author shijianpeng
 */
@Data
public class PlcLostContactBatch implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主鍵ID
     */
    private Long id;

    /**
     * 批次號
     */
    private String batchNo;

    /**
     * 供應商標識 (PA-平安)
     */
    private String supplierCode;

    /**
     * 送修時間
     */
    private Date submitTime;

    /**
     * 狀態: PROCESSING-報送中, SUCCESS-修復成功, FAILED-修復失敗
     */
    private String status;

    /**
     * 失敗原因
     */
    private String failReason;

    /**
     * 創建人
     */
    private String createdBy;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     * 創建時間
     */
    private Date createdAt;

    /**
     * 更新時間
     */
    private Date updatedAt;
}
