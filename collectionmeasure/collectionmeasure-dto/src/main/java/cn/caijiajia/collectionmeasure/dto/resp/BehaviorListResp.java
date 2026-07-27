package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BehaviorListResp {


    private Long id;

    @JSONField(format = "yyyy-MM-dd")
    private Date dealDate;

    private String employeeNo;

    private String realName;

    private String dealType;

    private String dealTypeDesc;

    private String countType;

    private BigDecimal amount;

    private String remark;

    private Integer deleteStatus;

    private String operator;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date operatorTime;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    private String tenantCode;

    private String tenantCodeDesc;

}
