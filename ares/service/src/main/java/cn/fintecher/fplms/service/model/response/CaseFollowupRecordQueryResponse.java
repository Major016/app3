package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.service.model.request.FollowupAttributeDTO;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @Author: jian.li
 * @Description:
 * @Date 2018/9/29
 */
@Data
public class CaseFollowupRecordQueryResponse {

    private Long id;

    @ApiModelProperty("电话流水id")
    private String callId;
    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty("催记时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    @ApiModelProperty("呼叫类型")
    private Integer callType;
    @ApiModelProperty("联系人姓名")
    private String contName;
    @ApiModelProperty("社会关系")
    private String relationShip;
    @ApiModelProperty("电话号码")
    private String targetPhone;
    @ApiModelProperty("电话码")
    private String phoneCode;
    @ApiModelProperty("操作人姓名")
    private String operatorRealName;
    @ApiModelProperty("备注")
    private String followContent;
    @ApiModelProperty("录音地址")
    private String recordFileUrl;

    @ApiModelProperty("录音ID")
    private Long recordFileUrlId;

    @ApiModelProperty("是否可以播放录音")
    private Boolean isPlay;
    @ApiModelProperty("操作人Id")
    private Long operatorId;

    @ApiModelProperty("拨打时间")
    @JSONField(format = "HH:mm:ss")
    private Date callTime;

    @ApiModelProperty("结束时间")
    @JSONField(format = "HH:mm:ss")
    private Date endTime;

    private List<FollowupAttributeDTO> attributeList;

    @ApiModelProperty("操作时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date operatorTime;

    @ApiModelProperty("调解案件号")
    private String medNo;

    @ApiModelProperty("是否含有同屏辅助记录")
    private Boolean hasScreenAssistRecord;

    @ApiModelProperty("电话码（AI）")
    private String aiPhoneCode;

    @ApiModelProperty("催记（Ai）")
    private String aiCollectionRecord;

    @ApiModelProperty("是否可以补充总结")
    private Boolean isRepair;

    @ApiModelProperty("flowId")
    private String flowId;

    @ApiModelProperty("联系人id")
    private Long contId;

    @ApiModelProperty("callRecord呼叫类型名称")
    private String callTypeDesc;

}
