package cn.caijiajia.collectionchannel.dto.resp.repay;

import cn.caijiajia.collectionchannel.dto.resp.PageBaseResp;
import cn.caijiajia.collectionchannel.dto.vo.Repay.RepayVO;
import io.swagger.annotations.ApiModel;
import lombok.*;

/**
 * 还款分页
 *
 * @author shijianpeng
 */
@ApiModel("还款分页响应")
@Data
@EqualsAndHashCode(callSuper = true)
public class RepayPageResp extends PageBaseResp<RepayVO> {
    private static final long serialVersionUID = -4760471721103346327L;
}
