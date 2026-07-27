package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 一键外呼请求
 * @author kounn
 * @date 2021/9/26
 * @Description
 */
@Data
public class PersonalPhoneRequest {

    @ApiModelProperty("客户号集合")
    private List<String> caseNumbers;

    @ApiModelProperty("号码类型集合")
    private List<String> contactTypes;

    @ApiModelProperty("任务名称")
    private String campaignName;

    @ApiModelProperty("电话拨打状态")
    private String statusCode;

    @ApiModelProperty("话务供应商")
    private String telService;

    @ApiModelProperty("线路类型")
    private String circuitType;

    @ApiModelProperty("是否立即拨打")
    private Boolean dialImmediately;
}
