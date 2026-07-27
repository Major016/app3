package cn.caijiajia.aresplus.dto.resp.reduction;

import cn.caijiajia.aresplus.dto.resp.file.FileResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 减免审批详情
 *
 * @author shijianpeng
 */
@Data
public class ApplyDetailResp implements Serializable {
    private static final long serialVersionUID = 1010149696948540367L;
    @ApiModelProperty("客户姓名")
    private String customerName;
    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("减免范围")
    private String adjustExceedCode;
    @ApiModelProperty("减免范围描述")
    private String adjustExceedDesc;
    @ApiModelProperty("减免分类")
    private String adjustType;
    @ApiModelProperty("减免原因")
    private String adjustReason;
    @ApiModelProperty("客户最高减免金额")
    private Integer uidMaxAdjustAmount;
    @ApiModelProperty("申请减免金额")
    private Integer adjustTotalAmount;
    @ApiModelProperty("减免说明")
    private String description;
    @ApiModelProperty("是否需要签署赋强公证:是-YES，否-NO")
    private String needNotary;
    @ApiModelProperty("减免文件")
    private List<FileResp> reductionFiles;
}
