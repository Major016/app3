package cn.fintecher.fplms.common.enums;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import com.fasterxml.jackson.annotation.JsonCreator;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.StringUtils;

/**
 * CourtTrialResults
 *
 * @author: chengyaunbo
 * @Date: 2020 -03-24 15:50
 * @Description: 法务庭审结果(调解 / 判决 / 撤诉)
 */
public enum CourtTrialResults implements EnumMessage {
    /**
     * Mediate court trial results.
     */
    @ApiModelProperty("调解")
    MEDIATE,
    /**
     * Sentence court trial results.
     */
    @ApiModelProperty("判决")
    SENTENCE,
    /**
     * Drop court trial results.
     */
    @ApiModelProperty("撤诉")
    DROP;

    /**
     * From value court trial results.
     *
     * @param str the str
     * @return the court trial results
     */
    @JsonCreator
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
    }

}
