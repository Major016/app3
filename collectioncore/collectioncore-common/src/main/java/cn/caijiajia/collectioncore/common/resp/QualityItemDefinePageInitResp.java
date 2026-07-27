package cn.caijiajia.collectioncore.common.resp;

import cn.caijiajia.collectioncore.common.vo.QualityProcessKeyVo;
import cn.caijiajia.collectioncore.common.vo.QualityUnionPageVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @description: 质检项新增页面初始化
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-02-08 20:19
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "QualityItemDefinePageInitResp", description = "质检项新增页面初始化响应实体")
public class QualityItemDefinePageInitResp {

    @ApiModelProperty("BPM流程key初始列表")
    private List<QualityProcessKeyVo> bpmProcessKeyList;

    @ApiModelProperty("关联系统页面初始列表")
    private List<QualityUnionPageVo> unionSysPageList;
}
