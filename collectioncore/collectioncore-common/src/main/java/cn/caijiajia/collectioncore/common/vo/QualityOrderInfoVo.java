package cn.caijiajia.collectioncore.common.vo;

import cn.caijiajia.collectioncore.common.utils.PageBean;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author wdy
 * @date 2022-02-28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityOrderInfoVo {

    @ApiModelProperty("质检单号")
    private String qualityOrderNo;

    @ApiModelProperty("质检项")
    private String qualityItemName;

    @ApiModelProperty("关联主键")
    private String unionPagePkValue;

    @ApiModelProperty("责任人姓名")
    private String liableStaffName;

    @ApiModelProperty("质检项")
    private String qualityItemCode;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("修改人")
    private String updatedBy;

    @ApiModelProperty("备注")
    private String remark;

    private String isIllegalResult;

    @ApiModelProperty("业务场景编码名称")
    private String bizSceneNamePath;

    @ApiModelProperty("初始化违规项列表")
    PageBean<QualityItemCodeInfoVo> resultPage;

    @ApiModelProperty("最终违规项列表")
    PageBean<QualityItemCodeInfoVo> finalResultPage;

    @ApiModelProperty("自定义参数信息")
    List<QualityOrderSelfParamVo> selfParamList;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("审核信息")
    private QualityOrderFlowRecordVo orderFlowRecordVo;

}
