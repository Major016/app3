package cn.caijiajia.collection.common.req.featurestore;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 查询特征平台请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "查询特征平台请求")
@Data
public class FeatureStoreReq implements Serializable {
    private static final long serialVersionUID = -1904421837248082417L;
    @ApiModelProperty("流水号")
    @NotBlank(message = "流水号不为空")
    private String bizSerial;
    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("特征Key")
    private List<String> featureKeyList;
    @ApiModelProperty("参数")
    private Map<String, Object> param;
}
