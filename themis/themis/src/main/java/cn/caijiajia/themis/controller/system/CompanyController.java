package cn.caijiajia.themis.controller.system;

import cn.caijiajia.themis.aop.ResourceAuth;
import cn.caijiajia.themis.application.service.system.CompanyService;
import cn.caijiajia.themis.dto.req.law.CompanyConfigReq;
import cn.caijiajia.themis.dto.req.law.CompanyListReq;
import cn.caijiajia.themis.dto.req.law.CompanyReq;
import cn.caijiajia.themis.dto.req.law.CompanyUpdateReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.law.*;
import cn.caijiajia.themis.dto.vo.system.DictVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * The type Company controller.
 *
 * @Author dengyuanshuai
 * @Description 公司管理相关接口
 * @Date 2023 /9/13
 */
@Slf4j
@RestController
@RequestMapping("/company")
@Api(value = "公司管理相关接口")
public class CompanyController {

    @Resource
    private CompanyService companyService;

    /**
     * Gets company name list.
     *
     * @param req the req
     * @return the company name list
     */
    @ApiOperation(value = "公司名称列表[主要用于委案/出让]", notes = "公司名称列表[主要用于委案/出让]")
    @PostMapping("/name/list")
    public CommonResp<PageResp<CompanyListResp>> getCompanyNameList(@Valid @RequestBody CompanyListReq req) {
        return CommonResp.ok(companyService.getCompanyNameList(req));
    }

    /**
     * Gets company law suit mode.
     *
     * @param companyCode the company code
     * @return the company law suit mode
     */
    @ApiOperation(value = "获取公司模式[主要用于委案]", notes = "获取公司模式[主要用于委案]")
    @GetMapping("/suit/mode/get")
    public CommonResp<List<DictVO>> getCompanyLawSuitMode(@RequestParam("companyCode") String companyCode) {
        return CommonResp.ok(companyService.getCompanyLawSuitMode(companyCode));
    }

    /**
     * Query company assigned subject info common resp.
     *
     * @param companyCode the company code
     * @return the common resp
     */
    @GetMapping("/assignedSubject")
    @ApiOperation(value = "受让主体查询[主要用于委案/出让]", notes = "受让主体查询[主要用于委案/出让]")
    public CommonResp<List<CompanyAssignedSubjectInfoResp>> queryCompanyAssignedSubjectInfo(@RequestParam("companyCode") String companyCode) {
        return CommonResp.ok(companyService.queryCompanyAssignedSubjectInfoByCompanyCode(companyCode));
    }

    /**
     * Gets company list.
     *
     * @param req the req
     * @return the company list
     */
    @ApiOperation(value = "公司列表", notes = "公司列表")
    @ResourceAuth(resourceId = 844)
    @GetMapping("/list")
    public CommonResp<PageResp<CompanyListResp>> getCompanyList(@Valid CompanyListReq req) {
        return CommonResp.ok(companyService.getCompanyList(req));
    }

    /**
     * Gets company.
     *
     * @param req the req
     * @return the company
     */
    @ApiOperation(value = "公司详情", notes = "公司详情")
    @ResourceAuth(resourceId = 844)
    @GetMapping("/get")
    public CommonResp<CompanyResp> getCompany(@Valid CompanyReq req) {
        return CommonResp.ok(companyService.getCompany(req));
    }

    /**
     * Gets simple company.
     *
     * @param req the req
     * @return the simple company
     */
    @ApiOperation(value = "公司简要详情", notes = "公司简要详情")
    @GetMapping("/simple/get")
    public CommonResp<CompanyResp> getSimpleCompany(@Valid CompanyReq req) {
        return CommonResp.ok(companyService.getSimpleCompany(req));
    }

    /**
     * Gets company config.
     *
     * @param req the req
     * @return the company config
     */
    @ApiOperation(value = "公司配置", notes = "公司配置")
    @ResourceAuth(resourceId = 846)
    @GetMapping("/config/get")
    public CommonResp<CompanyConfigResp> getCompanyConfig(@Valid CompanyConfigReq req) {
        return CommonResp.ok(companyService.getCompanyConfig(req));
    }

    /**
     * Update company common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "公司编辑", notes = "公司编辑")
    @ResourceAuth(resourceId = 845)
    @PostMapping("/update")
    public CommonResp<?> updateCompany(@Valid @RequestBody CompanyUpdateReq req) {
        companyService.checkBeforeUpdateCompany(req);
        companyService.updateCompany(req);
        return CommonResp.ok();
    }
}
