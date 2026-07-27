package cn.fintecher.fplms.common.model;

import cn.fintecher.fplms.common.enums.BackgroundType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: jian.li
 * @Description: BackgroundMessageModel
 * @Date 2019/1/18
 */
@Data
public class BgMessageModel {

    @ApiModelProperty(value = "背景任务类型")
    private BackgroundType backgroundType;

    public BgMessageModel(BackgroundType backgroundType) {
        this.backgroundType = backgroundType;
    }
}
