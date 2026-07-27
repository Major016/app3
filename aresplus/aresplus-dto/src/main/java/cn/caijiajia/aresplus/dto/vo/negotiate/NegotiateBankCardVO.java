package cn.caijiajia.aresplus.dto.vo.negotiate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 卡信息
 *
 * @author shijianpeng
 */
@Data
public class NegotiateBankCardVO implements Serializable {
    private static final long serialVersionUID = -1984722939410867865L;
    @ApiModelProperty(value = "开户行")
    private String bankName;
    @ApiModelProperty(value = "银行后四位")
    private String cardNo;
}
