package cn.caijiajia.collectionchannel.dto.resp.file;

import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 文件校验响应
 *
 * @author shijianpeng
 */
@ApiModel("文件校验响应")
@Data
@EqualsAndHashCode(callSuper = true)
public class BpoFileCheckResp extends BaseResp {
    private static final long serialVersionUID = -2081510739661843455L;
    @ApiModelProperty("校验信息")
    private List<String> message;
}
