package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.entity.domain.CaseRemark;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by wugq on 2021/1/19 14:24
 */
@Data
public class CaseRemarkSyncRequest {

    @ApiModelProperty(notes = "案件号")
    private String caseNumber;

    @ApiModelProperty(value = "案件备注")
    private CaseRemark caseRemark;

    @ApiModelProperty(value = "操作类型 0-新增 1-修改 2-删除")
    private Integer type;

}
