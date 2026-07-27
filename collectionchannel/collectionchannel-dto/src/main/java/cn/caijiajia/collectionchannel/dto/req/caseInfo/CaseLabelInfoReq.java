package cn.caijiajia.collectionchannel.dto.req.caseInfo;

import cn.caijiajia.collectionchannel.dto.req.BaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * The type Case label info req.
 *
 * @author shijianpeng
 */
@ApiModel("案件标签请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class CaseLabelInfoReq extends BaseReq {
    private static final long serialVersionUID = 7668892034395568264L;
    @ApiModelProperty("uid")
    @NotBlank(message = "uid不能为空")
    private String uid;
    @ApiModelProperty("key")
    @NotBlank(message = "key不能为空")
    private String key;
}
