package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PerformBaseInfoDetailsResp {

    @ApiModelProperty("队列名称")
    private String queueName;

    @ApiModelProperty("难度系数")
    private Integer difficultyDegree;

    @ApiModelProperty("绩效基数")
    private List<CityBaseRes> cityBaseList;

    @ApiModelProperty("业务线")
    private String tenantCode;

    @ApiModelProperty("业务线描述")
    private String tenantCodeDesc;

}