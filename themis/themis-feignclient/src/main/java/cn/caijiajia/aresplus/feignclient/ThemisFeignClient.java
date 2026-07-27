package cn.caijiajia.aresplus.feignclient;

import cn.caijiajia.themis.dto.req.asset.AssigneeQueryReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.asset.AssigneeInfoResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * themis
 *
 * @author shijianpeng
 */
@FeignClient(name = "themis", path = "/themis")
public interface ThemisFeignClient {

    /**
     * 查询订单受让方信息
     *
     * @param req 订单号请求对象
     * @return 受让方信息响应
     */
    @PostMapping("/api/asset/query-assignee-info")
    CommonResp<AssigneeInfoResp> queryAssigneeInfo(@RequestBody AssigneeQueryReq req);
}
