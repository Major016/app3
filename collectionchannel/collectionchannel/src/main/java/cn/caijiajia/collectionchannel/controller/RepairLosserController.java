package cn.caijiajia.collectionchannel.controller;

import cn.caijiajia.collectionchannel.aop.TenantCode;
import cn.caijiajia.collectionchannel.application.service.repair.RepairLosserService;
import cn.caijiajia.collectionchannel.dto.req.lostcontactrepair.QueryVirtualNumberReq;
import cn.caijiajia.collectionchannel.dto.req.repair.RepairLosserReq;
import cn.caijiajia.collectionchannel.dto.req.repair.RepairResultQueryReq;
import cn.caijiajia.collectionchannel.dto.resp.lostcontactrepair.QueryVirtualNumberResp;
import cn.caijiajia.collectionchannel.dto.resp.repair.RepairLosserResp;
import cn.caijiajia.collectionchannel.dto.resp.repair.RepairResultQueryResp;
import cn.caijiajia.collectionchannel.infrastructure.context.TenantContextHolder;
import cn.caijiajia.collectionchannel.infrastructure.dto.TenantConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 修复失联Controller - 修复失联和虚拟号查询
 *
 * @author wuqihao
 */
@Slf4j
@RestController
public class RepairLosserController {

    @Resource
    private RepairLosserService repairLosserService;

    /**
     * 修复失联接口
     *
     * @param request 修复失联请求
     * @return 修复失联响应
     */
    @PostMapping("/repair/losser")
    public RepairLosserResp repairLosser(@Valid @RequestBody RepairLosserReq request) {
        log.info("收到修复失联请求, batchNo: {}, dataSize: {}",
                request.getBatchNo(),
                request.getDataList() != null ? request.getDataList().size() : 0);

        return repairLosserService.repairLosser(request);
    }

    /**
     * 查询虚拟号 - Step 17
     *
     * ares → collectionchannel: 查询虚拟号
     * collectionchannel → gw → pinan: 查询虚拟号
     * pinan → gw → collectionchannel: 返回虚拟号
     *
     * @param request 虚拟号查询请求
     * @return 虚拟号响应，包含virtualCode用于拨打
     */
    @TenantCode
    @PostMapping("/lostContactRepair/queryVirtualNumber")
    public QueryVirtualNumberResp queryVirtualNumber(@Valid @RequestBody QueryVirtualNumberReq request) {
        log.info("收到虚拟号查询请求: virtualId={}, callingNumber={}", request.getVirtualId(), request.getShowNumber());

        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            log.error("租户配置不存在");
            return QueryVirtualNumberResp.fail("-1", "租户配置不存在");
        }

        try {
            // Step 18-22: 调用虚拟号查询服务
            QueryVirtualNumberResp response = repairLosserService.queryVirtualNumber(request);

            log.info("虚拟号查询完成: success={}", response.isSuccess());
            return response;

        } catch (Exception e) {
            log.error("虚拟号查询异常", e);
            return QueryVirtualNumberResp.fail("-1", "虚拟号查询异常");
        }
    }

    /**
     * 获取补全数据接口 - 查询修复结果
     *
     * 用于轮询查询之前提交的修复批次的补全结果
     *
     * @param request 查询请求（只需提供 batchNo）
     * @return 补全数据响应
     */
    @PostMapping("/more/repairResult")
    public RepairResultQueryResp queryRepairResult(@Valid @RequestBody RepairResultQueryReq request) {
        log.info("收到获取补全数据请求, batchNo: {}", request.getBatchNo());

        return repairLosserService.queryRepairResult(request);
    }
}

