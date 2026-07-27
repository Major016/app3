package cn.caijiajia.collectionchannel.dto.resp.file;

import cn.caijiajia.collectionchannel.dto.resp.PageBaseResp;
import cn.caijiajia.collectionchannel.dto.vo.file.BpoFileVO;
import io.swagger.annotations.ApiModel;
import lombok.*;

/**
 * 文件列表查询接口响应
 *
 * @author shijianpeng
 */
@ApiModel("文件列表查询接口响应")
@Data
@EqualsAndHashCode(callSuper = true)
public class BpoFileListResp extends PageBaseResp<BpoFileVO> {
    private static final long serialVersionUID = 7734994483285393853L;
}
