package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckInfoCursorReq {

    @ApiModelProperty("费用类型编码")
    private String feeCode;

    @ApiModelProperty("对账周期开始时间")
    private Date cycleBeginTime;

    @ApiModelProperty("生效日")
    private Date cycleEndTime;

    private String statementAccountCode;
}
