package cn.caijiajia.aresjob.ares.domain;


import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 员工坐席表
 * @TableName plc_user_agent_record
 */
@Table(name ="plc_user_agent_record")
public class PlcUserAgentRecord {
    /**
     * 主键ID
     */
    @Id
    private Long id;

    /**
     * 员工ID
     */
    private Long userId;

    /**
     * 电工工号
     */
    private String employeeNumber;

    /**
     * 所属机构ID
     */
    private Long deptId;

    /**
     * 员工坐席号
     */
    private String agentId;

    /**
     * 员工分机号
     */
    private String agentExt;

    /**
     * 话务商
     */
    private String telService;

    /**
     * 删除状态  0：未删除；1：已删除
     */
    private String deleteStatus;

    /**
     * 创建人ID
     */
    private Long cperatorId;

    /**
     * 创建人姓名
     */
    private String createdRealName;

    /**
     * 修改人ID
     */
    private Long updatedId;

    /**
     * 修改人姓名
     */
    private String updatedRealName;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改时间
     */
    private Date updatedAt;


    /**
     * 主键ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 主键ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 员工ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 员工ID
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 电工工号
     */
    public String getEmployeeNumber() {
        return employeeNumber;
    }

    /**
     * 电工工号
     */
    public void setEmployeeNumber(String employeeNumber) {
        this.employeeNumber = employeeNumber;
    }

    /**
     * 所属机构ID
     */
    public Long getDeptId() {
        return deptId;
    }

    /**
     * 所属机构ID
     */
    public void setDeptId(Long deptId) {
        this.deptId = deptId;
    }

    /**
     * 员工坐席号
     */
    public String getAgentId() {
        return agentId;
    }

    /**
     * 员工坐席号
     */
    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    /**
     * 员工分机号
     */
    public String getAgentExt() {
        return agentExt;
    }

    /**
     * 员工分机号
     */
    public void setAgentExt(String agentExt) {
        this.agentExt = agentExt;
    }

    /**
     * 话务商
     */
    public String getTelService() {
        return telService;
    }

    /**
     * 话务商
     */
    public void setTelService(String telService) {
        this.telService = telService;
    }

    /**
     * 删除状态  0：未删除；1：已删除
     */
    public String getDeleteStatus() {
        return deleteStatus;
    }

    /**
     * 删除状态  0：未删除；1：已删除
     */
    public void setDeleteStatus(String deleteStatus) {
        this.deleteStatus = deleteStatus;
    }

    /**
     * 创建人ID
     */
    public Long getCperatorId() {
        return cperatorId;
    }

    /**
     * 创建人ID
     */
    public void setCperatorId(Long cperatorId) {
        this.cperatorId = cperatorId;
    }

    /**
     * 创建人姓名
     */
    public String getCreatedRealName() {
        return createdRealName;
    }

    /**
     * 创建人姓名
     */
    public void setCreatedRealName(String createdRealName) {
        this.createdRealName = createdRealName;
    }

    /**
     * 修改人ID
     */
    public Long getUpdatedId() {
        return updatedId;
    }

    /**
     * 修改人ID
     */
    public void setUpdatedId(Long updatedId) {
        this.updatedId = updatedId;
    }

    /**
     * 修改人姓名
     */
    public String getUpdatedRealName() {
        return updatedRealName;
    }

    /**
     * 修改人姓名
     */
    public void setUpdatedRealName(String updatedRealName) {
        this.updatedRealName = updatedRealName;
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
     * 修改时间
     */
    public Date getUpdatedAt() {
        return updatedAt;
    }

    /**
     * 修改时间
     */
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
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
        PlcUserAgentRecord other = (PlcUserAgentRecord) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getUserId() == null ? other.getUserId() == null : this.getUserId().equals(other.getUserId()))
            && (this.getEmployeeNumber() == null ? other.getEmployeeNumber() == null : this.getEmployeeNumber().equals(other.getEmployeeNumber()))
            && (this.getDeptId() == null ? other.getDeptId() == null : this.getDeptId().equals(other.getDeptId()))
            && (this.getAgentId() == null ? other.getAgentId() == null : this.getAgentId().equals(other.getAgentId()))
            && (this.getAgentExt() == null ? other.getAgentExt() == null : this.getAgentExt().equals(other.getAgentExt()))
            && (this.getTelService() == null ? other.getTelService() == null : this.getTelService().equals(other.getTelService()))
            && (this.getDeleteStatus() == null ? other.getDeleteStatus() == null : this.getDeleteStatus().equals(other.getDeleteStatus()))
            && (this.getCperatorId() == null ? other.getCperatorId() == null : this.getCperatorId().equals(other.getCperatorId()))
            && (this.getCreatedRealName() == null ? other.getCreatedRealName() == null : this.getCreatedRealName().equals(other.getCreatedRealName()))
            && (this.getUpdatedId() == null ? other.getUpdatedId() == null : this.getUpdatedId().equals(other.getUpdatedId()))
            && (this.getUpdatedRealName() == null ? other.getUpdatedRealName() == null : this.getUpdatedRealName().equals(other.getUpdatedRealName()))
            && (this.getCreatedAt() == null ? other.getCreatedAt() == null : this.getCreatedAt().equals(other.getCreatedAt()))
            && (this.getUpdatedAt() == null ? other.getUpdatedAt() == null : this.getUpdatedAt().equals(other.getUpdatedAt()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getUserId() == null) ? 0 : getUserId().hashCode());
        result = prime * result + ((getEmployeeNumber() == null) ? 0 : getEmployeeNumber().hashCode());
        result = prime * result + ((getDeptId() == null) ? 0 : getDeptId().hashCode());
        result = prime * result + ((getAgentId() == null) ? 0 : getAgentId().hashCode());
        result = prime * result + ((getAgentExt() == null) ? 0 : getAgentExt().hashCode());
        result = prime * result + ((getTelService() == null) ? 0 : getTelService().hashCode());
        result = prime * result + ((getDeleteStatus() == null) ? 0 : getDeleteStatus().hashCode());
        result = prime * result + ((getCperatorId() == null) ? 0 : getCperatorId().hashCode());
        result = prime * result + ((getCreatedRealName() == null) ? 0 : getCreatedRealName().hashCode());
        result = prime * result + ((getUpdatedId() == null) ? 0 : getUpdatedId().hashCode());
        result = prime * result + ((getUpdatedRealName() == null) ? 0 : getUpdatedRealName().hashCode());
        result = prime * result + ((getCreatedAt() == null) ? 0 : getCreatedAt().hashCode());
        result = prime * result + ((getUpdatedAt() == null) ? 0 : getUpdatedAt().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", userId=").append(userId);
        sb.append(", employeeNumber=").append(employeeNumber);
        sb.append(", deptId=").append(deptId);
        sb.append(", agentId=").append(agentId);
        sb.append(", agentExt=").append(agentExt);
        sb.append(", telService=").append(telService);
        sb.append(", deleteStatus=").append(deleteStatus);
        sb.append(", cperatorId=").append(cperatorId);
        sb.append(", createdRealName=").append(createdRealName);
        sb.append(", updatedId=").append(updatedId);
        sb.append(", updatedRealName=").append(updatedRealName);
        sb.append(", createdAt=").append(createdAt);
        sb.append(", updatedAt=").append(updatedAt);
        sb.append("]");
        return sb.toString();
    }
}