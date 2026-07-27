package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.service.model.RepayRecordModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class RepayRecordResponse {

    @ApiModelProperty("总记录数")
    private Integer totalSize;


    @ApiModelProperty("还款记录列表")
    private List<RepayRecordModel> repayRecords;
}
