package cn.caijiajia.aresplus.dto.resp.caseinfo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 记录同屏辅助流水响应
 *
 * @author shijianpeng
 */
@ApiModel("记录同屏辅助流水响应")
@Data
public class CaseScreenAssistCreateResp implements Serializable {
    private static final long serialVersionUID = -5761873164528126119L;
    @ApiModelProperty(value = "渠道场景")
    private String channel;
    @ApiModelProperty(value = "客户Uid")
    private String uid;
    @ApiModelProperty(value = "联系人Id")
    private Long contId;
    @ApiModelProperty(value = "经办Id")
    private String helperId;
    @ApiModelProperty(value = "话务Id")
    private String callId;
    @ApiModelProperty(value = "同屏辅助流水IdEn")
    private String screenAssistRecordIdEn;
}
