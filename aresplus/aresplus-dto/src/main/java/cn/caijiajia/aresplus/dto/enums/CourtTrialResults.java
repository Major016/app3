package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author: chengyaunbo
 * @Date: 2020-03-24 15:50
 * @Description: 法务庭审结果(调解/判决/撤诉)
 */
public enum CourtTrialResults implements EnumMessage {
    @ApiModelProperty("调解")
    MEDIATE,
    @ApiModelProperty("判决")
    SENTENCE,
    @ApiModelProperty("撤诉")
    DROP;

   /* @JsonCreator
    public static CourtTrialResults fromValue(String str) {
        if(StringUtils.isBlank(str)){
            return null;
        }
        for (CourtTrialResults statusEnum : CourtTrialResults.values()) {
            if (statusEnum.name().equals(str)) {
                return statusEnum;
            }
        }
        throw new CjjServerException(ErrorResponseConstant.ENUM_ILLEGAL_CODE,
                String.format(ErrorResponseConstant.ENUM_ILLEGAL_MSG, str));
    }*/

}
