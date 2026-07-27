package cn.caijiajia.collectioncore.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author wdy
 * @date 2022-02-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityItemDefineInfoVo{

    /**
     * 质检项编码
     */
    @ApiModelProperty("质检项编码")
    private String qualityItemCode;

    /**
     * 质检项名称
     */
    @ApiModelProperty("质检项名称")
    private String qualityItemName;

    /**
     * 业务场景编码
     */
    @ApiModelProperty("业务场景编码")
    private String bizSceneCode;

    @ApiModelProperty("业务场景中文")
    private String bizSceneNamePath;

    /**
     * BPM流程Key
     */
    @ApiModelProperty("BPM流程Key")
    private String bpmProcessKey;

    /**
     * 关联页面编码
     */
    @ApiModelProperty("关联页面编码")
    private String unionPageCode;

    private String unionName;

    /**
     * 启用状态(0-禁用，1-启用)
     */
    @ApiModelProperty("启用状态(0-禁用，1-启用)")
    private Integer enabledStatus;

    @ApiModelProperty("违规项列表")
    private List<IllegalItem> illegalItems;

    @ApiModelProperty("自定义参数代码列表")
    private List<SelfParam> selfParams;

    @Data
    @AllArgsConstructor
    public static class IllegalItem{
        @ApiModelProperty("违规项编码")
        private String illegalItemCode;

        @ApiModelProperty("违规项名称")
        private String illegalItemName;

        @ApiModelProperty("违规等级")
        private Integer illegalLevel;
    }

    @Data
    @AllArgsConstructor
    public static class SelfParam{
        @ApiModelProperty("自定义参数编码")
        private String selfParamCode;

        @ApiModelProperty("自定义参数名称")
        private String selfParamName;
    }
}
