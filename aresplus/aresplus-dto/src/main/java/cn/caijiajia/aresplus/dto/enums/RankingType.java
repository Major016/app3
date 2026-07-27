package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: qijigui
 * @CreateDate: 2018/12/26$ 15:22$
 * @Description:
 */
public enum RankingType implements EnumMessage {
//按回款金额排名
    @ApiModelProperty("按回款金额排名")
    PAYBACK_AMOUNT,
    @ApiModelProperty("按回款案件数量")
    PAYBACK_NUM,
    @ApiModelProperty("按回款率排名")
    PAYBACK_RATE,
}
