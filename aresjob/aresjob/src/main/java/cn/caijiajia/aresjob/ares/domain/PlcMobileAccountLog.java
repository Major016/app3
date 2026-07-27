package cn.caijiajia.aresjob.ares.domain;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 工作手机账号拉链表
 * @TableName plc_mobile_account_log
 */
@Table(name ="plc_mobile_account_log")
public class PlcMobileAccountLog {
    /**
     * 自增主键
     */
    @Id
    private Long id;

    /**
     * 变更的plc_mobile_account 中的主键id
     */
    private Long mobileAccountId;

    /**
     * 变更类型：create update delete
     */
    private String changeType;

    /**
     * 员工用户名
     */
    private String staffUserName;

    /**
     * 手机供应商
     */
    private String mobileSupplier;

    /**
     * 手机账号
     */
    private String mobileAccount;

    /**
     * 设备号
     */
    private String deviceId;

    /**
     * 手机号码
     */
    private String mobileNumber;

    /**
     * 卡槽2手机号
     */
    @Column(name = "mobile_number_2")
    private String mobileNumber2;

    /**
     * 当前使用卡槽
     */
    private Integer currentSimSlot;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     * 是否删除
     */
    private Integer isDeleted;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     * 失效时间
     */
    private Date invalidDate;


    /**
     * 自增主键
     */
    public Long getId() {
        return id;
    }

    /**
     * 自增主键
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 变更的plc_mobile_account 中的主键id
     */
    public Long getMobileAccountId() {
        return mobileAccountId;
    }

    /**
     * 变更的plc_mobile_account 中的主键id
     */
    public void setMobileAccountId(Long mobileAccountId) {
        this.mobileAccountId = mobileAccountId;
    }

    /**
     * 变更类型：create update delete
     */
    public String getChangeType() {
        return changeType;
    }

    /**
     * 变更类型：create update delete
     */
    public void setChangeType(String changeType) {
        this.changeType = changeType;
    }

    /**
     * 员工用户名
     */
    public String getStaffUserName() {
        return staffUserName;
    }

    /**
     * 员工用户名
     */
    public void setStaffUserName(String staffUserName) {
        this.staffUserName = staffUserName;
    }

    /**
     * 手机供应商
     */
    public String getMobileSupplier() {
        return mobileSupplier;
    }

    /**
     * 手机供应商
     */
    public void setMobileSupplier(String mobileSupplier) {
        this.mobileSupplier = mobileSupplier;
    }

    /**
     * 手机账号
     */
    public String getMobileAccount() {
        return mobileAccount;
    }

    /**
     * 手机账号
     */
    public void setMobileAccount(String mobileAccount) {
        this.mobileAccount = mobileAccount;
    }

    /**
     * 设备号
     */
    public String getDeviceId() {
        return deviceId;
    }

    /**
     * 设备号
     */
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    /**
     * 手机号码
     */
    public String getMobileNumber() {
        return mobileNumber;
    }

    /**
     * 手机号码
     */
    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    /**
     * 卡槽2手机号
     */
    public String getMobileNumber2() {
        return mobileNumber2;
    }

    /**
     * 卡槽2手机号
     */
    public void setMobileNumber2(String mobileNumber2) {
        this.mobileNumber2 = mobileNumber2;
    }

    /**
     * 当前使用卡槽
     */
    public Integer getCurrentSimSlot() {
        return currentSimSlot;
    }

    /**
     * 当前使用卡槽
     */
    public void setCurrentSimSlot(Integer currentSimSlot) {
        this.currentSimSlot = currentSimSlot;
    }

    /**
     * 创建人
     */
    public String getCreatedBy() {
        return createdBy;
    }

    /**
     * 创建人
     */
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    /**
     * 更新人
     */
    public String getUpdatedBy() {
        return updatedBy;
    }

    /**
     * 更新人
     */
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    /**
     * 是否删除
     */
    public Integer getIsDeleted() {
        return isDeleted;
    }

    /**
     * 是否删除
     */
    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    /**
     * 创建时间
     */
    public Date getCreatedAt() {
        return createdAt;
    }

    /**
     * 创建时间
     */
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * 更新时间
     */
    public Date getUpdatedAt() {
        return updatedAt;
    }

    /**
     * 更新时间
     */
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * 失效时间
     */
    public Date getInvalidDate() {
        return invalidDate;
    }

    /**
     * 失效时间
     */
    public void setInvalidDate(Date invalidDate) {
        this.invalidDate = invalidDate;
    }

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        PlcMobileAccountLog other = (PlcMobileAccountLog) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getMobileAccountId() == null ? other.getMobileAccountId() == null : this.getMobileAccountId().equals(other.getMobileAccountId()))
            && (this.getChangeType() == null ? other.getChangeType() == null : this.getChangeType().equals(other.getChangeType()))
            && (this.getStaffUserName() == null ? other.getStaffUserName() == null : this.getStaffUserName().equals(other.getStaffUserName()))
            && (this.getMobileSupplier() == null ? other.getMobileSupplier() == null : this.getMobileSupplier().equals(other.getMobileSupplier()))
            && (this.getMobileAccount() == null ? other.getMobileAccount() == null : this.getMobileAccount().equals(other.getMobileAccount()))
            && (this.getDeviceId() == null ? other.getDeviceId() == null : this.getDeviceId().equals(other.getDeviceId()))
            && (this.getMobileNumber() == null ? other.getMobileNumber() == null : this.getMobileNumber().equals(other.getMobileNumber()))
            && (this.getMobileNumber2() == null ? other.getMobileNumber2() == null : this.getMobileNumber2().equals(other.getMobileNumber2()))
            && (this.getCurrentSimSlot() == null ? other.getCurrentSimSlot() == null : this.getCurrentSimSlot().equals(other.getCurrentSimSlot()))
            && (this.getCreatedBy() == null ? other.getCreatedBy() == null : this.getCreatedBy().equals(other.getCreatedBy()))
            && (this.getUpdatedBy() == null ? other.getUpdatedBy() == null : this.getUpdatedBy().equals(other.getUpdatedBy()))
            && (this.getIsDeleted() == null ? other.getIsDeleted() == null : this.getIsDeleted().equals(other.getIsDeleted()))
            && (this.getCreatedAt() == null ? other.getCreatedAt() == null : this.getCreatedAt().equals(other.getCreatedAt()))
            && (this.getUpdatedAt() == null ? other.getUpdatedAt() == null : this.getUpdatedAt().equals(other.getUpdatedAt()))
            && (this.getInvalidDate() == null ? other.getInvalidDate() == null : this.getInvalidDate().equals(other.getInvalidDate()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getMobileAccountId() == null) ? 0 : getMobileAccountId().hashCode());
        result = prime * result + ((getChangeType() == null) ? 0 : getChangeType().hashCode());
        result = prime * result + ((getStaffUserName() == null) ? 0 : getStaffUserName().hashCode());
        result = prime * result + ((getMobileSupplier() == null) ? 0 : getMobileSupplier().hashCode());
        result = prime * result + ((getMobileAccount() == null) ? 0 : getMobileAccount().hashCode());
        result = prime * result + ((getDeviceId() == null) ? 0 : getDeviceId().hashCode());
        result = prime * result + ((getMobileNumber() == null) ? 0 : getMobileNumber().hashCode());
        result = prime * result + ((getMobileNumber2() == null) ? 0 : getMobileNumber2().hashCode());
        result = prime * result + ((getCurrentSimSlot() == null) ? 0 : getCurrentSimSlot().hashCode());
        result = prime * result + ((getCreatedBy() == null) ? 0 : getCreatedBy().hashCode());
        result = prime * result + ((getUpdatedBy() == null) ? 0 : getUpdatedBy().hashCode());
        result = prime * result + ((getIsDeleted() == null) ? 0 : getIsDeleted().hashCode());
        result = prime * result + ((getCreatedAt() == null) ? 0 : getCreatedAt().hashCode());
        result = prime * result + ((getUpdatedAt() == null) ? 0 : getUpdatedAt().hashCode());
        result = prime * result + ((getInvalidDate() == null) ? 0 : getInvalidDate().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", mobileAccountId=").append(mobileAccountId);
        sb.append(", changeType=").append(changeType);
        sb.append(", staffUserName=").append(staffUserName);
        sb.append(", mobileSupplier=").append(mobileSupplier);
        sb.append(", mobileAccount=").append(mobileAccount);
        sb.append(", deviceId=").append(deviceId);
        sb.append(", mobileNumber=").append(mobileNumber);
        sb.append(", mobileNumber2=").append(mobileNumber2);
        sb.append(", currentSimSlot=").append(currentSimSlot);
        sb.append(", createdBy=").append(createdBy);
        sb.append(", updatedBy=").append(updatedBy);
        sb.append(", isDeleted=").append(isDeleted);
        sb.append(", createdAt=").append(createdAt);
        sb.append(", updatedAt=").append(updatedAt);
        sb.append(", invalidDate=").append(invalidDate);
        sb.append("]");
        return sb.toString();
    }
}