package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: chengyuanbo
 * @Description: 实体ID策略字段数据
 * @Date 2020/12/20
 */
@Data
public class EntityStrategyDataModel {

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "code值")
    private String code;


    private EntityStrategyDataModel(String name, String code) {
        this.name = name;
        this.code = code;
    }

    /**
     * 创建
     *
     * @param name
     * @param code
     * @return
     */
    public static EntityStrategyDataModel getInstance(String name, String code) {
        return new EntityStrategyDataModel(name, code);
    }
}
