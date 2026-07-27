package cn.caijiajia.collection.bo.colcrm;


import cn.caijiajia.collection.common.serialzer.MobileLastSerializer;
import cn.caijiajia.customersystem.common.constant.MgmStatus;
import com.alibaba.fastjson.annotation.JSONField;

import java.util.Date;

/**
 * @author winter
 * @date 2019-04-29
 */
public class M2MgmInfoVo {
    private String m2Name;
    @JSONField(serializeUsing = MobileLastSerializer.class)
    private String m2Mobile;
    private Integer m1OfferValue;
    private String m1OfferStatus;
    private MgmStatus status;
    private Date createdAt;
    private Date updatedAt;

    public String getM2Name() {
        return m2Name;
    }

    public void setM2Name(String m2Name) {
        this.m2Name = m2Name;
    }

    public String getM2Mobile() {
        return m2Mobile;
    }

    public void setM2Mobile(String m2Mobile) {
        this.m2Mobile = m2Mobile;
    }

    public Integer getM1OfferValue() {
        return m1OfferValue;
    }

    public void setM1OfferValue(Integer m1OfferValue) {
        this.m1OfferValue = m1OfferValue;
    }

    public String getM1OfferStatus() {
        return m1OfferStatus;
    }

    public void setM1OfferStatus(String m1OfferStatus) {
        this.m1OfferStatus = m1OfferStatus;
    }

    public MgmStatus getStatus() {
        return status;
    }

    public void setStatus(MgmStatus status) {
        this.status = status;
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
