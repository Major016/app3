package cn.caijiajia.collectionchannel.application.service.repair;

import cn.caijiajia.collectionchannel.dto.req.lostcontactrepair.QueryVirtualNumberReq;
import cn.caijiajia.collectionchannel.dto.req.repair.RepairLosserReq;
import cn.caijiajia.collectionchannel.dto.req.repair.RepairResultQueryReq;
import cn.caijiajia.collectionchannel.dto.resp.lostcontactrepair.QueryVirtualNumberResp;
import cn.caijiajia.collectionchannel.dto.resp.repair.RepairLosserResp;
import cn.caijiajia.collectionchannel.dto.resp.repair.RepairResultQueryResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 修复失联服务
 *
 * @author wuqihao
 */
@Slf4j
@Service
public class RepairLosserService {

    @Resource
    private PinanApiProxy pinanApiProxy;

    /**
     * 修复失联客户信息
     *
     * @param request 修复失联请求
     * @return 修复失联响应
     */
    public RepairLosserResp repairLosser(@Valid RepairLosserReq request) {
        try {
            RepairLosserResp response = pinanApiProxy.repairLosser(request);

            log.info("修复失联API调用成功, code: {}, msg: {}, dataSize: {}",
                    response.getCode(), response.getMsg(),
                    response.getData() != null ? response.getData().size() : 0);

            return response;

        } catch (RuntimeException e) {
            log.warn("修复失联API调用失败", e);
            throw e;
        } catch (Exception e) {
            log.warn("修复失联API调用失败", e);
            throw new RuntimeException("修复失联API调用失败: " + e.getMessage(), e);
        }
    }

    /**
     * 查询虚拟号 - 调用平安金服中间号接口获取虚拟号
     *
     * Step 18-19: ares要求的参数 → 构建平安金服API所需参数
     * Step 18-19: 调用出口网关 → 平安金服 中间号接口
     * Step 20-21: 平安金服返回虚拟号 → 出口网关返回
     * Step 22: 返回给ares的virtualCode
     *
     * @param request 来自ares的请求，包含virtualId和showNumber(外显号码)
     * @return 虚拟号响应，包含virtualNo(对应ares的virtualCode)
     */
    public QueryVirtualNumberResp queryVirtualNumber(QueryVirtualNumberReq request) {
        log.info("查询虚拟号: virtualId={}, showNumber={}", request.getVirtualId(), request.getShowNumber());

        try {
            // 验证请求参数
            if (StringUtils.isBlank(request.getVirtualId())) {
                return QueryVirtualNumberResp.fail("-1", "虚拟Id不能为空");
            }

            // 获取虚拟号 - 由代理完全处理PinAn请求构建和签名
            QueryVirtualNumberResp response = pinanApiProxy.acquirePinAnVirtualNumber(
                request.getVirtualId(),
                request.getShowNumber()
            );

            if (response != null && response.isSuccess()) {
                log.info("虚拟号查询成功: virtualNo={}, code={}", response.getVirtualNo(), response.getCode());
                return response;
            }

            log.warn("虚拟号查询失败: code={}, msg={}", response != null ? response.getCode() : "null",
                      response != null ? response.getMsg() : "无响应");
            return QueryVirtualNumberResp.fail(
                response != null ? response.getCode() : "-1",
                response != null ? response.getMsg() : "虚拟号查询失败"
            );

        } catch (Exception e) {
            log.warn("查询虚拟号异常", e);
            return QueryVirtualNumberResp.fail("-1", "查询虚拟号异常");
        }
    }

    /**
     * 获取补全数据 - 查询修复结果
     *
     * 用于轮询查询之前提交的修复批次的补全结果
     *
     * @param request 查询请求（只需提供 batchNo）
     * @return 补全数据响应
     */
    public RepairResultQueryResp queryRepairResult(@Valid RepairResultQueryReq request) {
        try {
            RepairResultQueryResp response = pinanApiProxy.queryRepairResult(request);

            log.info("获取补全数据API调用成功, code: {}, msg: {}, dataSize: {}, successCount: {}, failCount: {}",
                    response.getCode(), response.getMsg(),
                    response.getData() != null ? response.getData().size() : 0,
                    response.getSuccessfulItems().size(),
                    response.getFailedItems().size());

            // 根据响应码记录不同级别的日志
            if (response.isInProgress()) {
                log.info("批次 {} 处理中, code: {}, msg: {}", request.getBatchNo(), response.getCode(), response.getMsg());
            } else if (response.isNonRetryableError()) {
                log.warn("批次 {} 查询失败（不可重试）, code: {}, msg: {}", request.getBatchNo(), response.getCode(), response.getMsg());
            } else if (!response.isQuerySuccess()) {
                log.warn("批次 {} 查询失败, code: {}, msg: {}", request.getBatchNo(), response.getCode(), response.getMsg());
            }

            return response;

        } catch (RuntimeException e) {
            log.warn("获取补全数据API调用失败", e);
            throw e;
        } catch (Exception e) {
            log.warn("获取补全数据API调用失败", e);
            throw new RuntimeException("获取补全数据API调用失败: " + e.getMessage(), e);
        }
    }
}
