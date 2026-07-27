package cn.caijiajia.aresplus.dto.resp.caseinfo;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 同屏辅助流水列表响应
 *
 * @author shijianpeng
 */
@ApiModel("同屏辅助流水列表响应")
@Data
public class CaseScreenAssistRecordListResp implements Serializable {
    private static final long serialVersionUID = 7600926226279119817L;
    @ApiModelProperty(value = "会话Id")
    private String sessionId;
    @ApiModelProperty(value = "发起时间:yyyy-dd-mm HH:mm:ss")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date applyTime;
    @ApiModelProperty(value = "话务场景Code")
    private String callType;
    @ApiModelProperty(value = "话务场景描述")
    private String callTypeDesc;
    @ApiModelProperty(value = "发起人")
    private String applyName;
    @ApiModelProperty(value = "接收人")
    private String receiveName;
    @ApiModelProperty(value = "会话时长")
    private Long time;
    @ApiModelProperty(value = "发起状态描述")
    private String result;
}
