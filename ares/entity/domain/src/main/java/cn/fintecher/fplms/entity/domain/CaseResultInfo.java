package cn.fintecher.fplms.entity.domain;

import lombok.Data;
import org.hibernate.annotations.Proxy;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Proxy(lazy = false)
@Entity
@Table(name = "plc_case_result_info", schema = "ares", catalog = "")
@Data
public class CaseResultInfo {
    @Id
    private long id;
    private String uid;
    private String caseId;
    private String customerNo;
    private String batchNo;
    private String strategyCode;
    private String ruleCode;
    private String smsTemplate;
    private String lawTemplate;
    private Date createdAt;
    private Date updatedAt;
    private String newFlag;
    private String tenantCode;

    @Id
    @Column(name = "id", nullable = false)
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @Basic
    @Column(name = "uid", nullable = false, length = 36)
    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    @Basic
    @Column(name = "case_id", nullable = false, length = 64)
    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    @Basic
    @Column(name = "customer_no", nullable = false, length = 50)
    public String getCustomerNo() {
        return customerNo;
    }

    public void setCustomerNo(String customerNo) {
        this.customerNo = customerNo;
    }

    @Basic
    @Column(name = "batch_no", nullable = false, length = 50)
    public String getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo;
    }

    @Basic
    @Column(name = "strategy_code", nullable = true, length = 50)
    public String getStrategyCode() {
        return strategyCode;
    }

    public void setStrategyCode(String strategyCode) {
        this.strategyCode = strategyCode;
    }

    @Basic
    @Column(name = "rule_code", nullable = true, length = 50)
    public String getRuleCode() {
        return ruleCode;
    }

    public void setRuleCode(String ruleCode) {
        this.ruleCode = ruleCode;
    }

    @Basic
    @Column(name = "sms_template", nullable = true, length = 50)
    public String getSmsTemplate() {
        return smsTemplate;
    }

    public void setSmsTemplate(String smsTemplate) {
        this.smsTemplate = smsTemplate;
    }

    @Basic
    @Column(name = "law_template", nullable = true, length = 50)
    public String getLawTemplate() {
        return lawTemplate;
    }

    public void setLawTemplate(String lawTemplate) {
        this.lawTemplate = lawTemplate;
    }

    @Basic
    @Column(name = "created_at", nullable = false)
    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @Basic
    @Column(name = "updated_at", nullable = false)
    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Basic
    @Column(name = "new_flag", nullable = false)
    public String getNewFlag() {
        return newFlag;
    }

    public void setNewFlag(String newFlag) {
        this.newFlag = newFlag;
    }

    @Basic
    @Column(name = "tenant_code", nullable = false)
    public String getTenantCode() {
        return tenantCode;
    }

    public void setTenantCode(String tenantCode) {
        this.tenantCode = tenantCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        CaseResultInfo that = (CaseResultInfo) o;
        return id == that.id && Objects.equals(uid, that.uid) && Objects.equals(caseId, that.caseId) && Objects.equals(customerNo, that.customerNo) && Objects.equals(batchNo, that.batchNo) && Objects.equals(strategyCode, that.strategyCode) && Objects.equals(ruleCode, that.ruleCode) && Objects.equals(smsTemplate, that.smsTemplate) && Objects.equals(lawTemplate, that.lawTemplate) && Objects.equals(createdAt, that.createdAt) && Objects.equals(updatedAt, that.updatedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, uid, caseId, customerNo, batchNo, strategyCode, ruleCode, smsTemplate, lawTemplate, createdAt, updatedAt);
    }
}
