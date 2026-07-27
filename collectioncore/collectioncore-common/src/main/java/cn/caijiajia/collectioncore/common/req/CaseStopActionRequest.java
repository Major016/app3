package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "CaseStopActionRequest", description = "停催动作请求实体")
public class CaseStopActionRequest {
    @ApiModelProperty("流水号")
    private String bizSerial;
    @ApiModelProperty("停催信息")
    List<PredictStopCallReq> predictStopCallList;



}
