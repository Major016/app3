package cn.caijiajia.collectioncore.common.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * WorkPhoneSmsCountResp
 *
 * @author shijianpeng
 */
@Data
public class WorkPhoneSmsCountResp {
    @ApiModelProperty("计数")
    private String count;
}