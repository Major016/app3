package cn.caijiajia.collection.dto;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2024/1/24
 */
@Data
@ApiModel(value = "PlcPersonalContactResp",description = "联系人信息查询响应实体")
public class PlcPersonalContactResp {
    @ApiModelProperty("主键id")
    private Long id;

    @ApiModelProperty("联系人姓名")
    private String contName;

    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty("联系信息值")
    private String contValue;

    @ApiModelProperty("社会关系")
    private String socialRelation;

    @ApiModelProperty("号码关系")
    private String contactRelation;

    @ApiModelProperty("号码新旧类型")
    private String type;

    @ApiModelProperty("关联号码类型（自填联系人，非自填联系人）")
    private String relationType;

    @ApiModelProperty("号码来源ori_sys(原始)/phn_sys（号码平台）")
    private String source;

    @ApiModelProperty("号码平台号码的号码场景")
    private String sourceScene;

    @ApiModelProperty("号码平台的号码类型")
    private String phnSystemPhoneType;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
}
