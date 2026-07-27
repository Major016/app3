package cn.fintecher.fplms.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * SupplementMsg
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SupplementMsg implements Serializable {
    // 序列化
    private static final long serialVersionUID = 1000123456789123456L;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("唯一流水号")
    private String bizNo;

    @ApiModelProperty("业务来源")
    private String source;

    @ApiModelProperty("")
    private String trigger;

    @ApiModelProperty("手机号")
    private String mobile;



}
