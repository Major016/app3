package cn.caijiajia.aresplus.dto.req.repay;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * OfflineRepayRecordListReq
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class OfflineRepayListReq extends PageRequest {
    private static final long serialVersionUID = 7893736763071271740L;
    @ApiModelProperty(value = "客户姓名")
    private String customerName;
    @ApiModelProperty(value = "客户Uid")
    private String uid;
    @ApiModelProperty(value = "预约开始时间：格式yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;
    @ApiModelProperty(value = "预约结束时间：格式yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;
    @ApiModelProperty(value = "预约状态")
    private String status;
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "预约单号")
    private String reserveNo;
    @ApiModelProperty(value = "类型:0代表当前预约成功的 1代表历史数据")
    @NotNull(message = "类型不能为空")
    private Integer type;

    @ApiModelProperty(value = "当前登录用户信息", hidden = true)
    @NotNull(message = "当前登录用户信息不能为空")
    private BaseUserModel baseUserModel;
}
