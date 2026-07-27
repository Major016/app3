package cn.caijiajia.aresjob.ares.domain;

import java.util.Date;

/**
 * 失聯修復虛擬Id表
 */
public class PlcLostContactVirtualId {
    /**
     * 主鍵
     */
    private Long id;

    /**
     * 明細表ID
     */
    private Long detailId;

    /**
     * 虛擬Id
     */
    private String virtualId;

    /**
     * 最近聯繫日期
     */
    private Date latelyContactTime;

    /**
     * 最近接通時間
     */
    private Date latelyAnswerTime;

    /**
     * 最近電話碼
     */
    private String latelyPhoneCode;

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

    public Long getDetailId() {
        return detailId;
    }

    public void setDetailId(Long detailId) {
        this.detailId = detailId;
    }

    public String getVirtualId() {
        return virtualId;
    }

    public void setVirtualId(String virtualId) {
        this.virtualId = virtualId == null ? null : virtualId.trim();
    }

    public Date getLatelyContactTime() {
        return latelyContactTime;
    }

    public void setLatelyContactTime(Date latelyContactTime) {
        this.latelyContactTime = latelyContactTime;
    }

    public Date getLatelyAnswerTime() {
        return latelyAnswerTime;
    }

    public void setLatelyAnswerTime(Date latelyAnswerTime) {
        this.latelyAnswerTime = latelyAnswerTime;
    }

    public String getLatelyPhoneCode() {
        return latelyPhoneCode;
    }

    public void setLatelyPhoneCode(String latelyPhoneCode) {
        this.latelyPhoneCode = latelyPhoneCode == null ? null : latelyPhoneCode.trim();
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
