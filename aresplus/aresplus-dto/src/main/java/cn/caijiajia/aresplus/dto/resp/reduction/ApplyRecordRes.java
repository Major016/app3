package cn.caijiajia.aresplus.dto.resp.reduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplyRecordRes {

    @ApiModelProperty("减免分类code")
    private String adjustGroupCode;

    @ApiModelProperty("减免分类")
    private String adjustGroupName;

    @ApiModelProperty("减免原因")
    private List<ReasonBo> reasonBoList;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReasonBo{
        @ApiModelProperty("减免原因code")
        String adjustReasonCode;

        @ApiModelProperty("减免原因")
        String adjustReasonName;
    }

}
