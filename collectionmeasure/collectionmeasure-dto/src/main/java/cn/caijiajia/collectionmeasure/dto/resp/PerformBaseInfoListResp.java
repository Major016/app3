package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PerformBaseInfoListResp{

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("队列名称")
    private String queueName;

    @ApiModelProperty("难度系数")
    private Integer difficultyDegree;

    @ApiModelProperty("操作人")
    private String operator;

    @ApiModelProperty("操作时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date operatorTime;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdTime;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedTime;

    @ApiModelProperty("业务线")
    private String tenantCode;


    @ApiModelProperty("业务线描述")
    private String tenantCodeDesc;

}
