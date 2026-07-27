package cn.caijiajia.textengine.acl.req.kbcore;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.Map;

/**
 * 知识资源检索请求
 *
 * @author ouguobao
 * @date 2026/02/13
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("知识资源检索请求")
public class KnowledgeResourceSearchReq {

    @ApiModelProperty(value = "资源类型", required = true, example = "SCRIPT",
            notes = "SCRIPT-话术, INTENT-意图, CONTENT-知识内容, FAQ_LIST-问答集, SECTION-段落")
    @NotBlank(message = "资源类型不能为空")
    private String resourceType;

    @ApiModelProperty(value = "业务线", example = "postLoan", notes = "贷后、电销等")
    private String tenant;

    @ApiModelProperty(value = "资料编码",
            notes = "资料的code")
    private String materialCode;

    // ==================== 话术场景核心字段 ====================

    @ApiModelProperty(value = "意图名称", example = "想还款",
            notes = "【话术场景必填】通过意图查询关联的话术")
    private String intent;

    @ApiModelProperty(value = "业务类型",
            notes = "【话术场景可选】用于过滤特定业务类型的话术")
    private String businessType;


    // ==================== 通用控制字段 ====================

    @ApiModelProperty(value = "返回数量限制", example = "10")
    private Integer limit = 10;

    @ApiModelProperty(value = "是否随机返回", example = "false",
            notes = "true-随机打乱结果, false-按默认排序")
    private Boolean random = true;
}
