package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.model.strategy.StrategySource;
import cn.fintecher.fplms.common.model.strategy.StrategySymbol;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author: chengyuanbo
 * @Description: 实体ID策略支持字段
 * @Date 2020/12/19
 */
@Data
public class EntityStrategyFieldModel {

    @ApiModelProperty(value = "字段中文名称")
    private String name;

    @ApiModelProperty(value = "字段名")
    private String field;

    @ApiModelProperty(value = "关系")
    private StrategySymbol symbol;

    @ApiModelProperty(value = "来源")
    private StrategySource source;

    @ApiModelProperty(value = "KEY关键词")
    private String key;

    @ApiModelProperty(value = "数据列")
    private List<EntityStrategyDataModel> dataList;

    @ApiModelProperty(value = "排序-内部使用")
    private int order;

}
