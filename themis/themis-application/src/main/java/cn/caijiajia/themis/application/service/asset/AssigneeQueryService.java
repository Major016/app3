package cn.caijiajia.themis.application.service.asset;

import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.asset.AssigneeInfoResp;

/**
 * 订单受让方信息查询服务
 */
public interface AssigneeQueryService {

    /**
     * 根据订单号查询受让方信息
     *
     * @param orderNo 订单号（必填）
     * @return 响应对象，包含：
     *         - code: 0 (成功), 10001 (参数错误), 10003 (系统异常)
     *         - data: 受让方信息或 null
     */
    CommonResp<AssigneeInfoResp> queryAssigneeInfo(String orderNo);
}
