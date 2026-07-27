package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: chengyuanbo
 * @Description: id返回实体
 * @Date 2021/03/22
 */
@Data
public class IdResponse {

    @ApiModelProperty(value = "案件ID")
    private Long id;

}
