package cn.caijiajia.collectioncore.common.resp.cycle;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/02
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ExternalCallCompensationLogResp", description = "循环补偿返回实体")
public class ExternalCallCompensationLogResp {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("接口供应商")
    private String channel;

    @ApiModelProperty("接口id对应的key")
    private String interfaceKey;

    @ApiModelProperty("调用参数")
    private String param;

    @ApiModelProperty("业务id")
    private String bizId;

    @ApiModelProperty("补偿次数")
    private Integer compensationNum;

    @ApiModelProperty("补偿实现类类目")
    private String beanName;

    @ApiModelProperty("补偿状态")
    private int status;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
}
