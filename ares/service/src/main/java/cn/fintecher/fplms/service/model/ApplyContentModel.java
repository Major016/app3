package cn.fintecher.fplms.service.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 审批内容
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplyContentModel implements Serializable {
    private static final long serialVersionUID = 7958703231180980647L;
    @ApiModelProperty("模板名称")
    private String templateName;
    @ApiModelProperty("模板内容")
    private String templateContent;
    @ApiModelProperty("工作手机操作类型")
    private String type;
    @ApiModelProperty("工作手机号")
    private String workPhoneNumber;
    @ApiModelProperty("工作手机账号")
    private String account;
    @ApiModelProperty("设备号")
    private String deviceId;
    @ApiModelProperty("申请原因")
    private String reason;


    @ApiModelProperty("申请原因")
    private ReductionApplyContentModel reductionApplyContentModel;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReductionApplyContentModel{
        @ApiModelProperty("客户姓名")
        String customerName;
        @ApiModelProperty("uid")
        String uid;
        @ApiModelProperty("减免范围")
        String adjustExceed;
        @ApiModelProperty("减免分类")
        String adjustType;
        @ApiModelProperty("减免原因")
        String adjustReason;
        @ApiModelProperty("客户最高减免金额")
        BigDecimal uidMaxAdjustAmount;
        @ApiModelProperty("申请减免金额")
        BigDecimal adjustTotalAmount;
        @ApiModelProperty("减免说明")
        String description;
        @ApiModelProperty("减免文件")
        List<ReductionFileModel> reductionFile;
        @ApiModelProperty("是否需要签署赋强公证:是-YES，否-NO")
        private String needNotary;
    }

}
