package cn.caijiajia.collectionchannel.dto.resp.deduct;

import cn.caijiajia.collectionchannel.dto.resp.PageBaseResp;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductRecordListVO;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 扣款查询列表响应
 *
 * @author shijianpeng
 */
@ApiModel("扣款查询列表响应")
@Data
@EqualsAndHashCode(callSuper = true)
public class DeductRecordListResp extends PageBaseResp<DeductRecordListVO> {
    private static final long serialVersionUID = 5186790679348327206L;
}
