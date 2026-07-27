package cn.caijiajia.collectioncore.common.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AiCallTemplateResp", description = "模板查询返回实体")
public class AiCallTemplateResp {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("模板号")
    private String templateCode;

    @ApiModelProperty("模板名称")
    private String templateName;

    @ApiModelProperty("渠道code")
    private String channelCode;

    @ApiModelProperty("渠道名称")
    private String channelName;

    @ApiModelProperty("渠道账号")
    private String channelAccount;

    @ApiModelProperty("渠道模板号")
    private String channelTemplateCode;

    @ApiModelProperty("外呼对象  0：本人  1：紧急联系人  2：一般联系人")
    private String outbondTarget;

    @ApiModelProperty("场景")
    private String bizScene;

    @ApiModelProperty("租户")
    private String tenant;

    @ApiModelProperty("状态   0：禁用    1：启用")
    private String status;

    @ApiModelProperty("参数列表")
    private String paramList;

    @ApiModelProperty("备注")
    private String memo;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("更新人")
    private String updatedBy;

    @ApiModelProperty("动作模式")
    private String actionMode;

    @ApiModelProperty("删除标识  0：删除    1：未删除")
    private String delFlag;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("模板参数信息详情")
    private List<ParamInfoResp> paramInfoList;
}
