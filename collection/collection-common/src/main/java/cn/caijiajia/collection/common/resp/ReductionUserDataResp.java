package cn.caijiajia.collection.common.resp;

import cn.caijiajia.collection.common.vo.ReductionUserDataVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * ReductionUserDataResp
 *
 * @author shijianpeng
 */
@ApiModel(description = "减免用户数据获取响应")
@Data
public class ReductionUserDataResp implements Serializable {
    private static final long serialVersionUID = -901381097541661764L;
    @ApiModelProperty("减免数据")
    private List<ReductionUserDataVO> reductionDataList;
    @ApiModelProperty("描述")
    private String description;
}