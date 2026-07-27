package cn.caijiajia.collectionchannel.dto.resp.file;

import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 文件上传及跑批确认请求
 *
 * @author shijianpeng
 */
@ApiModel("文件上传及跑批确认请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class BpoFileUploadResp extends BaseResp {
    private static final long serialVersionUID = 4134054741157199845L;
    @ApiModelProperty("校验信息")
    private List<String> message;
}

