package cn.caijiajia.aresplus.dto.req.system;

import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 消息处理请求
 *
 * @author shijianpeng
 */
@Data
public class MsgMarkReq {
    @ApiModelProperty("是否处理所有:YES-是,NO-否")
    @NotBlank(message = "是否处理所有不能为空")
    private String markAll;
    // 一键处理
    @ApiModelProperty("通知类型")
    private String noticeType;
    @ApiModelProperty("消息状态")
    private String msgStatus;
    // 指定处理
    @ApiModelProperty("消息Id")
    private List<Long> idList;
    // 处理状态
    @ApiModelProperty("目标消息状态")
    @NotEmpty(message = "目标消息状态不能为空")
    private String targetNoticeMsgStatus;
    @ApiModelProperty("用户信息")
    @NotNull(message = "用户信息不能为空")
    private BaseUserModel baseUserModel;
}
