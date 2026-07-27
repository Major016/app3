package cn.caijiajia.themis.controller.law;

import cn.caijiajia.themis.aop.ResourceAuth;
import cn.caijiajia.themis.application.service.law.LawContractService;
import cn.caijiajia.themis.domain.enums.LogOperation;
import cn.caijiajia.themis.dto.req.law.LawContractInfoQueryReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.law.LawContractInfoResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

/**
 * The type Law contract controller.
 *
 * @Author dengyuanshuai
 * @Description 协议相关接口
 * @Date 2023 /9/27
 */
@Slf4j
@RestController
@RequestMapping("/contract")
@Api(value = "协议相关接口")
public class ContractController {
    @Resource
    private LawContractService lawContractService;

    /**
     * Query contract info page common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @PostMapping("/list")
    @ApiOperation(value = "协议列表分页查询", notes = "协议列表分页查询")
    public CommonResp<PageResp<LawContractInfoResp>> queryContractInfoPage(@Valid @RequestBody LawContractInfoQueryReq req){
        return CommonResp.ok(lawContractService.queryContractInfoPage(req));
    }

    /**
     * Down load contract.
     *
     * @param response   the response
     * @param contractId the contract id
     */
    @ResourceAuth(resourceId = 849)
    @GetMapping("/download")
    @ApiOperation(value = "下载协议", notes = "下载协议")
    public void downLoadContract(HttpServletResponse response, @RequestParam("contractId") Long contractId){
        lawContractService.downLoadOrViewContract(response,contractId, LogOperation.CONTRACT_LIST_DOWNLOAD);
    }

    /**
     * View contract.
     *
     * @param response   the response
     * @param contractId the contract id
     */
    @ResourceAuth(resourceId = 848)
    @GetMapping("/view")
    @ApiOperation(value = "查看协议", notes = "查看协议")
    public void viewContract(HttpServletResponse response, @RequestParam("contractId") Long contractId){
        lawContractService.downLoadOrViewContract(response,contractId, LogOperation.CONTRACT_LIST_VIEW);
    }
}
