package cn.caijiajia.aresplus.dto.req.workOrder;

import cn.caijiajia.aresplus.domain.bo.file.FileOssInfo;
import cn.caijiajia.aresplus.domain.bo.file.FileUrlInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;


/**
 * 工单创建请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "工单创建请求")
@Data
public class WorkOrderCreateReq implements Serializable {
    private static final long serialVersionUID = -6059368561518734170L;
    @ApiModelProperty(value = "工单号")
    private String bpmNo;
    @ApiModelProperty(value = "uid")
    private String uid;
    @ApiModelProperty(value = "姓名")
    private String name;
    @ApiModelProperty(value = "custNo")
    private String caseNumber;
    @ApiModelProperty(value = "电话号码")
    private String mobile;
    @ApiModelProperty(value = "任务摘要")
    private String taskType;
    @ApiModelProperty(value = "工单类型")
    private String orderType;
    @ApiModelProperty(value = "可联时间")
    private Date contactTime;
    @ApiModelProperty(value = "可联号码")
    private String contactMobile;
    @ApiModelProperty(value = "是否加急")
    private String isUrgent;
    @ApiModelProperty(value = "停催号码")
    private String stopMobile;
    @ApiModelProperty(value = "停催原因")
    private String stopReason;
    @ApiModelProperty(value = "是否永久停催")
    private String isStopForever;
    @ApiModelProperty(value = "停催天数")
    private String stopDays;
    @ApiModelProperty(value = "停催类型")
    private String stopType;
    @ApiModelProperty(value = "工单发起人")
    private String promoter;
    @ApiModelProperty(value = "处理类型")
    private String handleType;
    @ApiModelProperty(value = "处理结果")
    private String handleResult;
    @ApiModelProperty(value = "沟通结果")
    private String contactResult;
    @ApiModelProperty(value = "沟通号码")
    private String contactPhone;
    @ApiModelProperty(value = "备注")
    private String remark;
    @ApiModelProperty(value = "电话流水id")
    private String callId;
    @ApiModelProperty(value = "客户标签")
    private String label;
    @ApiModelProperty(value = "是否工单申请")
    private String isHandleApply;
    @ApiModelProperty(value = "与客户关系")
    private String contactRelation;
    @ApiModelProperty(value = "问题描述")
    private String problemDescription;
    @ApiModelProperty(value = "发起渠道")
    private String source;
    @ApiModelProperty(value = "会话类型")
    private String sessionType;
    @ApiModelProperty(value = "投诉分类")
    private String complaintType;
    @ApiModelProperty(value = "投诉发生时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date complaintHappenTime;
    @ApiModelProperty(value = "渠道分类")
    private String channelType;
    @ApiModelProperty(value = "资方来源分类")
    private String assetSourceType;
    @ApiModelProperty(value = "案件归属", hidden = true)
    private String caseAttributionType;
    @ApiModelProperty("凭证")
    private List<FileUrlInfo> certificates;
    @ApiModelProperty("oss凭证")
    private List<FileOssInfo> ossCertificates;
}
