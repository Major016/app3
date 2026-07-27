package cn.caijiajia.collectioncore.common.resp;

import cn.caijiajia.collectioncore.common.vo.QualityIllegalClassifyVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @description: 违规分类查询树
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-01-29 17:34
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "QualityIllegalClassifyTreeResp", description = "违规分类树响应结果")
public class QualityIllegalClassifyTreeResp {

    private Integer code;

    private String message;

    @ApiModelProperty("违规分类树列表")
    private List<QualityIllegalClassifyVo> illegalClassifyVos;
}
