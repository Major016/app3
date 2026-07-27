package cn.caijiajia.aresplus.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 调解案件池上一个下一个请求
 *
 * @author shijianpeng
 */
@ApiModel("调解案件池上一个下一个请求")
@Data
public class MedCasePoolNextResp implements Serializable {
    private static final long serialVersionUID = -8514756457341643588L;
    @ApiModelProperty(value = "结果")
    private String result;
    @ApiModelProperty(value = "结果描述")
    private String description;
    @ApiModelProperty(value = "案件号")
    private String caseNumber;
    @ApiModelProperty(value = "uid")
    private String uid;
}
