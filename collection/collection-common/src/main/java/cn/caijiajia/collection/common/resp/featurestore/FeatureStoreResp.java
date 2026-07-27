package cn.caijiajia.collection.common.resp.featurestore;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * 查询特征平台响应
 *
 * @author shijianpeng
 */
@ApiModel(description = "查询特征平台响应")
@Data
public class FeatureStoreResp implements Serializable {
    private static final long serialVersionUID = -1904421837248082417L;
    @ApiModelProperty("返回值")
    private Map<String, String> result;
}
