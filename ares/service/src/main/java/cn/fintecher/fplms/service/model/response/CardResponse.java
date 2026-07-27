package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.service.model.CardModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 银行卡响应
 *
 * @author shijianpeng
 */
@Data
@ApiModel(value = "CardResponse", description = "银行卡响应")
public class CardResponse implements Serializable {
    private static final long serialVersionUID = 3270548182707963334L;
    @ApiModelProperty("银行卡列表")
    private List<CardModel> cards;
}
