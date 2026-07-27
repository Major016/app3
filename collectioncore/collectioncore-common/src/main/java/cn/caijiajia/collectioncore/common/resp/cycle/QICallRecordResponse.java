package cn.caijiajia.collectioncore.common.resp.cycle;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/13
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QICallRecordResponse {

    private Long id;

    @ApiModelProperty(value = "通话ID")
    private String callId;

    @ApiModelProperty(value = "亿讯uuID")
    private String callUuid;

    @ApiModelProperty(value = "客户id")
    private String uid;

    @ApiModelProperty(value = "亿讯通话ID")
    private String connId;

    @ApiModelProperty(value = "客户号")
    private String caseNumber;

    @ApiModelProperty(value = "客户联系人表id")
    private Long contId;

    @ApiModelProperty(value = "联系人姓名")
    private String contName;

    @ApiModelProperty(value = "社会关系")
    private String socialRelations;

    @ApiModelProperty(value = "呼叫方式 0:人工;1:AI")
    private String callMode;

    @ApiModelProperty(value = "联系人电话类型")
    private String phoneType;

    @ApiModelProperty(value = "主叫号码")
    private String ani;

    @ApiModelProperty(value = "被叫号码")
    private String dnis;

    @ApiModelProperty(value = "坐席号")
    private String agentId;

    @ApiModelProperty(value = "坐席工号")
    private String agentNo;

    @ApiModelProperty(value = "坐席userName")
    private String userName;

    @ApiModelProperty(value = "坐席姓名")
    private String agentName;

    @ApiModelProperty(value = "坐席分机")
    private String agentExt;

    @ApiModelProperty(value = "外呼结果(0:接通 1：振铃未接 2、关机等)")
    private String ringingResult;

    @ApiModelProperty(value = "拨打时间YYYYMMDDHHMMSS")
    private Date callTime;

    @ApiModelProperty(value = "应答时间YYYYMMDDHHMMSS")
    private Date answerTime;

    @ApiModelProperty(value = "结束时间YYYYMMDDHHMMSS")
    private Date endTime;

    @ApiModelProperty(value = "振铃时长-秒")
    private String ringLength;

    @ApiModelProperty(value = "通话时长-秒")
    private String talkLength;

    @ApiModelProperty(value = "录音文件地址")
    private String recordFileUrl;

    @ApiModelProperty(value = "呼叫类型 ")
    private Integer callType;

    @ApiModelProperty(value = "机构ID")
    private Long deptId;

    @ApiModelProperty(value = "机构名称")
    private String deptName;

    @ApiModelProperty("操作人Id")
    private Long operatorId;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    private Date updatedAt;

    /**
     * 线路前缀
     */
    private String phoneCircuitPrefix;
    /**
     * 被叫号码，不带线路前缀
     */
    private String phone;

}
