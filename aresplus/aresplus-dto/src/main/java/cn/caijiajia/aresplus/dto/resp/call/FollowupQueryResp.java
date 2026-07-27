package cn.caijiajia.aresplus.dto.resp.call;

import cn.caijiajia.aresplus.dto.vo.caseinfo.FollowupAttributeVO;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 电话流水查询响应
 *
 * @author shijianpeng
 */
@Data
public class FollowupQueryResp {
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("电话流水id")
    private String callId;
    @ApiModelProperty("客户号")
    private String caseNumber;
    @ApiModelProperty("操作人Id")
    private Long operatorId;
    @ApiModelProperty("操作时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date operatorTime;
    @ApiModelProperty("呼叫类型")
    private Integer callType;
    @ApiModelProperty("呼叫类型")
    private String callTypeDesc;
    @ApiModelProperty("联系人姓名")
    private String contName;
    @ApiModelProperty("社会关系")
    private String relationShip;
    @ApiModelProperty("拨打时间")
    @JSONField(format = "HH:mm:ss")
    private Date callTime;
    @ApiModelProperty("结束时间")
    @JSONField(format = "HH:mm:ss")
    private Date endTime;
    @ApiModelProperty("电话号码")
    private String targetPhone;
    @ApiModelProperty("电话码")
    private String phoneCode;
    @ApiModelProperty("电话码（AI）")
    private String aiPhoneCode;
    @ApiModelProperty("催记")
    private String followContent;
    @ApiModelProperty("催记（Ai）")
    private String aiCollectionRecord;
    @ApiModelProperty("操作人姓名")
    private String operatorRealName;
    @ApiModelProperty("扩展属性")
    private List<FollowupAttributeVO> attributeList;
    @ApiModelProperty("调解案件号")
    private String medNo;
    @ApiModelProperty("是否含有同屏辅助记录")
    private Boolean hasScreenAssistRecord;
    @ApiModelProperty("录音地址")
    private String recordFileUrl;
    @ApiModelProperty("录音ID")
    private Long recordFileUrlId;
    @ApiModelProperty("是否可以补充总结:true-可以，false-不可以")
    private Boolean isRepair;
    @ApiModelProperty("是否可以播放录音:true-可以，false-不可以")
    private Boolean isPlay;
}
