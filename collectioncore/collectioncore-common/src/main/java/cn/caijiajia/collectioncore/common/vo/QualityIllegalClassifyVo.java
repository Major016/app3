package cn.caijiajia.collectioncore.common.vo;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityIllegalClassifyVo {

    @ApiModelProperty("主键")
    private long id;
    @ApiModelProperty("业务场景")
    private String bizSceneCode;
    @ApiModelProperty("业务场景路径名称")
    private String bizSceneNamePath;

    @ApiModelProperty("违规分类")
    private String classifyCode;
    @ApiModelProperty("违规名称")
    private String classifyName;

    @ApiModelProperty("上级违规分类")
    private String parentClassifyCode;
    @ApiModelProperty("上级违规分类")
    private QualityIllegalClassifyVo parent;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("更新人")
    private String updatedBy;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
    @ApiModelProperty("下级违规分类集合")
    private List<QualityIllegalClassifyVo> children = new ArrayList();

}