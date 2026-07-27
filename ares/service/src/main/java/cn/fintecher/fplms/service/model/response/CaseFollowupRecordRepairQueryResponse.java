package cn.fintecher.fplms.service.model.response;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.Date;

@Data
public class CaseFollowupRecordRepairQueryResponse {

    private Long id;

    @ApiModelProperty("电话流水id")
    private String callId;

    @ApiModelProperty("呼叫类型")
    private Integer callType;

    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty(value = "拨打时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date callTime;

    @ApiModelProperty(value = "结束时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @ApiModelProperty(value = "电话拨打人")
    private String callName;

    @ApiModelProperty("补充催记处理状态：0未处理，1已处理")
    private Integer status;

    @ApiModelProperty("补充催记流水号")
    private String flowId;

    @ApiModelProperty(value = "补充催记时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date repairTime;

    @ApiModelProperty("补充催记操作人id")
    private Long repairId;

    @ApiModelProperty("补充催记操作人姓名")
    private String repairName;

    @ApiModelProperty(value = "创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("创建人id")
    private Long createdId;

    @ApiModelProperty("创建人姓名")
    private String createdName;

    @ApiModelProperty(value = "更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("更新人id")
    private Long updatedId;

    @ApiModelProperty("更新人姓名")
    private String updatedName;

    @ApiModelProperty("联系人姓名")
    private String contName;

    @ApiModelProperty("社会关系")
    private String socialRelation;

    @ApiModelProperty("号码类型")
    private String contactRelation;

    @ApiModelProperty("电话号码")
    private String contValue;

    @ApiModelProperty(value = "客户联系人表id")
    private Long contId;

    @ApiModelProperty("电话码（AI）")
    private String aiPhoneCode;

    @ApiModelProperty("催记（Ai）")
    private String aiCollectionRecord;

    @ApiModelProperty("callRecord呼叫类型名称")
    private String callTypeDesc;
}
