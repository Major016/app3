package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
* 停催锁单
* @TableName plc_collection_lock
*/
@Data
@Entity
@Table(name = "plc_collection_lock")
@org.hibernate.annotations.Table(appliesTo = "plc_collection_lock", comment = "停催锁单")
public class PlcCollectionLock implements Serializable {

    //序列化版本号
    private static final long serialVersionUID = -1011810210L;

    /**
    * 主键id
    */
    @ApiModelProperty("主键id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
    * 客户号
    */
    @ApiModelProperty("客户号")
    private String caseNumber;
    /**
    * 有效期
    */
    @ApiModelProperty("有效期")
    private Date expireDate;
    /**
    * 业务类型:stopcall:停催,reduce 减免
    */
    @ApiModelProperty("业务类型:stopcall:停催,reduce 减免")
    private String businessType;
    /**
    * 业务流水号
    */
    @ApiModelProperty("业务流水号")
    private String businessNo;
    /**
    * 状态lock:锁单，unlock:解锁
    */
    @ApiModelProperty("状态lock:锁单，unlock:解锁")
    private String status;
    /**
    * 备注
    */
    @ApiModelProperty("备注")
    private String remark;
    /**
    * 创建时间
    */
    @ApiModelProperty("创建时间")
    private Date createdAt;
    /**
    * 更新时间
    */
    @ApiModelProperty("更新时间")
    private Date updatedAt;


}
