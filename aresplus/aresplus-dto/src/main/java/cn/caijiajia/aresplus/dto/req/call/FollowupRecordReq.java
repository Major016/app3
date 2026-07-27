package cn.caijiajia.aresplus.dto.req.call;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import java.util.Date;
import java.util.List;

/**
 * 案件跟进记录查询参数
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class FollowupRecordReq extends PageRequest {
    private static final long serialVersionUID = 4995009274841674539L;
    @ApiModelProperty("客户号")
    @NotEmpty(message = "客户号不能为空")
    private List<String> caseNumbers;
    @ApiModelProperty("是否联系到人")
    private String isCanContactPerson;
    @ApiModelProperty("操作开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date operatorAtMin;
    @ApiModelProperty("操作结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date operatorAtMax;
    @ApiModelProperty("呼叫类型")
    private Integer callType;
    @ApiModelProperty("联系人姓名")
    private String contName;
    @ApiModelProperty("社会关系")
    private String relationShip;
    @ApiModelProperty("电话码")
    private String phoneCode;
    @ApiModelProperty("操作人")
    private String operatorRealName;

    @ApiModelProperty(value = "当前登录用户信息", hidden = true)
    private BaseUserModel baseUserModel;
}
