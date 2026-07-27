package cn.caijiajia.textengine.common.resp.api.csflow;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * <p>
 * Copyright (C) 2026 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2026/5/19 10:25
 * <p>
 *
 * @author wuyongle
 * @version V1.0.0
 * @desc 文档主要内容及变更信息说明
 * @datetime 2026/5/19 10:25
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "SessionCloseResp", description = "会话关闭")
public class SessionCloseResp {

    @ApiModelProperty(value = "会话状态：WAITING_INPUT-等待用户输入, COMPLETED-已完成, ERROR-异常")
    private String status;

    @ApiModelProperty(value = "结束原因（仅当 status=COMPLETED 或 ERROR 时返回），参见 FinishReason 枚举")
    private String endReason;
}
