package cn.caijiajia.collectionchannel.dto.resp.deduct;

import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 人工单个用户扣款-扣款提交响应
 *
 * @author shijianpeng
 */
@ApiModel("人工单个用户扣款-扣款提交响应")
@Data
@EqualsAndHashCode(callSuper = true)
public class DeductSingleManualResp extends BaseResp {
    private static final long serialVersionUID = -716760845620946331L;
}
