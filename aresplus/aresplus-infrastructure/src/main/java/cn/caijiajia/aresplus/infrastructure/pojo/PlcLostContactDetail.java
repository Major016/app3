package cn.caijiajia.aresplus.infrastructure.pojo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 失聯修復明細表
 *
 * @author shijianpeng
 */
@Data
public class PlcLostContactDetail implements Serializable {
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
     * 客戶UID
     */
    private String uid;

    /**
     * 客戶號
     */
    private String caseNumber;

    /**
     * 聯系人ID (送修號碼對應的聯系人ID)
     */
    private Long contactId;

    /**
     * 送修時間
     */
    private Date submitTime;

    /**
     * 狀態: PROCESSING-報送中, SUCCESS-修復成功, FAILED-修復失敗
     */
    private String status;

    /**
     * 修復標示
     */
    private String repairType;

    /**
     * 修復成功時間
     */
    private Date repairSuccessTime;

    /**
     * 修復到期時間
     */
    private Date repairExpireTime;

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
