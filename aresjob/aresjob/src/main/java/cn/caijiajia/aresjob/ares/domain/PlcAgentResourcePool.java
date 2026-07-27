package cn.caijiajia.aresjob.ares.domain;


import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 
 * @TableName plc_agent_resource_pool
 */
@Table(name ="plc_agent_resource_pool")
public class PlcAgentResourcePool {
    /**
     * 主键id
     */
    @Id
    private Long id;

    /**
     * 坐席号
     */
    private String agentId;

    /**
     * 分机号
     */
    private String agentExt;

    /**
     * 话务商
     */
    private String telService;

    /**
     * 是否占用  0：未占用；1：已占用
     */
    private Integer isUse;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;


    /**
     * 主键id
     */
    public Long getId() {
        return id;
    }

    /**
     * 主键id
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 坐席号
     */
    public String getAgentId() {
        return agentId;
    }

    /**
     * 坐席号
     */
    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    /**
     * 分机号
     */
    public String getAgentExt() {
        return agentExt;
    }

    /**
     * 分机号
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
     * 是否占用  0：未占用；1：已占用
     */
    public Integer getIsUse() {
        return isUse;
    }

    /**
     * 是否占用  0：未占用；1：已占用
     */
    public void setIsUse(Integer isUse) {
        this.isUse = isUse;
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
        PlcAgentResourcePool other = (PlcAgentResourcePool) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getAgentId() == null ? other.getAgentId() == null : this.getAgentId().equals(other.getAgentId()))
            && (this.getAgentExt() == null ? other.getAgentExt() == null : this.getAgentExt().equals(other.getAgentExt()))
            && (this.getTelService() == null ? other.getTelService() == null : this.getTelService().equals(other.getTelService()))
            && (this.getIsUse() == null ? other.getIsUse() == null : this.getIsUse().equals(other.getIsUse()))
            && (this.getCreatedAt() == null ? other.getCreatedAt() == null : this.getCreatedAt().equals(other.getCreatedAt()))
            && (this.getUpdatedAt() == null ? other.getUpdatedAt() == null : this.getUpdatedAt().equals(other.getUpdatedAt()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getAgentId() == null) ? 0 : getAgentId().hashCode());
        result = prime * result + ((getAgentExt() == null) ? 0 : getAgentExt().hashCode());
        result = prime * result + ((getTelService() == null) ? 0 : getTelService().hashCode());
        result = prime * result + ((getIsUse() == null) ? 0 : getIsUse().hashCode());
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
        sb.append(", agentId=").append(agentId);
        sb.append(", agentExt=").append(agentExt);
        sb.append(", telService=").append(telService);
        sb.append(", isUse=").append(isUse);
        sb.append(", createdAt=").append(createdAt);
        sb.append(", updatedAt=").append(updatedAt);
        sb.append("]");
        return sb.toString();
    }
}