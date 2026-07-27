package cn.caijiajia.aresjob.ares.domain;

import java.util.Date;

/**
 * 失聯修復明細表
 */
public class PlcLostContactDetail {
    /**
     * 主鍵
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
     * 送修號碼對應的聯繫人ID
     */
    private Long contactId;

    /**
     * 送修時間
     */
    private Date submitTime;

    /**
     * 狀態:PROCESSING-報送中,SUCCESS-修復成功,FAILED-修復失敗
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo == null ? null : batchNo.trim();
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid == null ? null : uid.trim();
    }

    public String getCaseNumber() {
        return caseNumber;
    }

    public void setCaseNumber(String caseNumber) {
        this.caseNumber = caseNumber == null ? null : caseNumber.trim();
    }

    public Long getContactId() {
        return contactId;
    }

    public void setContactId(Long contactId) {
        this.contactId = contactId;
    }

    public Date getSubmitTime() {
        return submitTime;
    }

    public void setSubmitTime(Date submitTime) {
        this.submitTime = submitTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status == null ? null : status.trim();
    }

    public String getRepairType() {
        return repairType;
    }

    public void setRepairType(String repairType) {
        this.repairType = repairType == null ? null : repairType.trim();
    }

    public Date getRepairSuccessTime() {
        return repairSuccessTime;
    }

    public void setRepairSuccessTime(Date repairSuccessTime) {
        this.repairSuccessTime = repairSuccessTime;
    }

    public Date getRepairExpireTime() {
        return repairExpireTime;
    }

    public void setRepairExpireTime(Date repairExpireTime) {
        this.repairExpireTime = repairExpireTime;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy == null ? null : createdBy.trim();
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy == null ? null : updatedBy.trim();
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
}
