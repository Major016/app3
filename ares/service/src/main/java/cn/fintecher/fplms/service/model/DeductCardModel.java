package cn.fintecher.fplms.service.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 扣款银行卡
 *
 * @author shijianpeng
 */
@ApiModel("扣款银行卡")
@Data
public class DeductCardModel implements Serializable {
    private static final long serialVersionUID = -5349338651806235064L;
    @ApiModelProperty("银行卡Id")
    private String cardId;
    @ApiModelProperty("银行卡号")
    private String cardNo;
    @ApiModelProperty("所属银行")
    private String bankName;
    @ApiModelProperty("是否默认卡：NO-否，YES-是")
    private String cardDefault;
}
