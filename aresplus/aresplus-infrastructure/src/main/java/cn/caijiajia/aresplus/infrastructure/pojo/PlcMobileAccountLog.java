package cn.caijiajia.aresplus.infrastructure.pojo;

import java.util.Date;

/**
 * 工作手机账号变更日志。
 *
 * <p>主表 {@code plc_mobile_account} 只保存当前有效配置，
 * 这张日志表用于记录每次账号删除、替换、卡槽调整前后的快照，方便审计和问题追溯。</p>
 */
public class PlcMobileAccountLog {
    /** 日志主键。 */
    private Long id;
    /** 对应主表 plc_mobile_account 的主键。 */
    private Long mobileAccountId;
    /** 员工账号。 */
    private String staffUserName;
    /** 供应商标识。 */
    private String mobileSupplier;
    /** 工作手机账号。 */
    private String mobileAccount;
    /** 设备号。 */
    private String deviceId;
    /** 卡 1 手机号。 */
    private String mobileNumber;
    /** 当前激活卡槽，默认 1。 */
    private Integer currentSimSlot = 1;
    /** 卡 2 手机号。 */
    private String mobileNumber2 = "";
    /** 创建人。 */
    private String createdBy;
    /** 更新人。 */
    private String updatedBy;
    /** 逻辑删除标识。 */
    private Boolean isDeleted;
    /** 创建时间。 */
    private Date createdAt;
    /** 更新时间。 */
    private Date updatedAt;
    /** 失效时间，用于标识该条日志何时被历史化。 */
    private Date invalidDate;
    /** 变更类型，如 DELETE。 */
    private String changeType;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getMobileAccountId() {
        return mobileAccountId;
    }

    public void setMobileAccountId(Long mobileAccountId) {
        this.mobileAccountId = mobileAccountId;
    }

    public String getStaffUserName() {
        return staffUserName;
    }

    public void setStaffUserName(String staffUserName) {
        this.staffUserName = staffUserName == null ? null : staffUserName.trim();
    }

    public String getMobileSupplier() {
        return mobileSupplier;
    }

    public void setMobileSupplier(String mobileSupplier) {
        this.mobileSupplier = mobileSupplier == null ? null : mobileSupplier.trim();
    }

    public String getMobileAccount() {
        return mobileAccount;
    }

    public void setMobileAccount(String mobileAccount) {
        this.mobileAccount = mobileAccount == null ? null : mobileAccount.trim();
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId == null ? null : deviceId.trim();
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber == null ? null : mobileNumber.trim();
    }

    public Integer getCurrentSimSlot() {
        return currentSimSlot;
    }

    public void setCurrentSimSlot(Integer currentSimSlot) {
        this.currentSimSlot = currentSimSlot;
    }

    public String getMobileNumber2() {
        return mobileNumber2;
    }

    public void setMobileNumber2(String mobileNumber2) {
        this.mobileNumber2 = mobileNumber2 == null ? null : mobileNumber2.trim();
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

    public Boolean getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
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

    public Date getInvalidDate() {
        return invalidDate;
    }

    public void setInvalidDate(Date invalidDate) {
        this.invalidDate = invalidDate;
    }

    public String getChangeType() {
        return changeType;
    }

    public void setChangeType(String changeType) {
        this.changeType = changeType == null ? null : changeType.trim();
    }
}
