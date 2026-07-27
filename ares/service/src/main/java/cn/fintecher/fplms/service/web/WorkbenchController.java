package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.caseinfo.ConsultRepaymentAddReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.ConsultRepaymentAutoCalculateReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.ConsultRepaymentGetReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.ConsultRepaymentUpdateReq;
import cn.caijiajia.aresplus.dto.req.workbech.RiskAdjustAmountRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.caseinfo.ConsultRepaymentAddResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.ConsultRepaymentAutoCalculateResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.ConsultRepaymentGetResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.ConsultRepaymentUpdateResp;
import cn.caijiajia.aresplus.dto.resp.workbech.RiskAdjustAmountFieldConfigResponse;
import cn.caijiajia.aresplus.dto.resp.workbech.RiskAdjustAmountListResponse;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.caijiajia.collectionbase.enums.RuleCategory;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.CaseSensitiveReq;
import cn.fintecher.fplms.service.model.response.PersonInfoResponse;
import cn.fintecher.fplms.service.service.auth.CaseSensitiveService;
import cn.fintecher.fplms.service.service.enums.PersonalInfoAttributeEnum;
import cn.fintecher.fplms.service.utils.AddressUtils;
import cn.fintecher.fplms.service.utils.UserUtil;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 工作台
 *
 * @author shijianpeng
 */
@RestController
@RequestMapping("/api/workbench")
public class WorkbenchController {
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;
    @Resource
    private CaseInfoFeignClient caseInfoFeignClient;
    @Resource
    private CaseSensitiveService caseSensitiveService;

    @ApiOperation(value = "风险调额信息搜索项数据获取", notes = "风险调额信息搜索项数据获取")
    @GetMapping("/risk/adjustment/field/config")
    public RiskAdjustAmountFieldConfigResponse getRiskAdjustmentFieldConfig(@ApiIgnore @CurrentOperator UserModel userModel) {
        return aresPlusFeignClient.getRiskAdjustmentFieldConfig(userModel.getToken());
    }

    @ApiOperation(value = "风险调额信息数据获取", notes = "风险调额信息数据获取")
    @PostMapping("/risk/adjustment/list")
    public PageResponse<RiskAdjustAmountListResponse> getRiskAdjustmentList(@RequestBody RiskAdjustAmountRequest request,
                                                                            @ApiIgnore @CurrentOperator UserModel userModel) {
        return aresPlusFeignClient.getRiskAdjustmentList(request, userModel.getToken());
    }

    /**
     * 电催作业-个人案件池-邮箱查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-个人案件池-邮箱查看")
    @PostMapping("/tel/personal/email/get")
    public PersonInfoResponse getTelPersonalEmailAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                           @ApiIgnore @CurrentOperator UserModel userModel,
                                                           @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.email.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.TEL);
        return caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
    }

    /**
     * 电催作业-个人案件池-证件号码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-个人案件池-证件号码查看")
    @PostMapping("/tel/personal/idCard/get")
    public PersonInfoResponse getTelPersonalIdCardAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                            @ApiIgnore @CurrentOperator UserModel userModel,
                                                            @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.idCard.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.TEL);
        return caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
    }

    /**
     * 电催作业-个人案件池-证件地址查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-个人案件池-证件地址查看")
    @PostMapping("/tel/personal/identAddress/get")
    public PersonInfoResponse getTelPersonalIdentAddressAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                  @ApiIgnore @CurrentOperator UserModel userModel,
                                                                  @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.identAddress.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.TEL);
        return caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
    }

    /**
     * 电催作业-个人案件池-公司名称查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-个人案件池-公司名称查看")
    @PostMapping("/tel/personal/companyName/get")
    public PersonInfoResponse getTelPersonalCompanyNameAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                 @ApiIgnore @CurrentOperator UserModel userModel,
                                                                 @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.companyName.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.TEL);
        return caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
    }

    /**
     * 电催作业-个人案件池-卡信息明码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-个人案件池-卡信息明码查看")
    @PostMapping("/tel/personal/cardNo/get")
    public PersonInfoResponse getTelPersonalCardNoAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                            @ApiIgnore @CurrentOperator UserModel userModel,
                                                            @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.cardNo.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.TEL);
        return caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
    }

    /**
     * 电催作业-个人案件池-号码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-个人案件池-号码查看")
    @PostMapping("/tel/personal/contactPhone/get")
    public PersonInfoResponse getTelPersonalContactPhoneAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                  @ApiIgnore @CurrentOperator UserModel userModel,
                                                                  @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.contactPhone.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.TEL);
        return caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
    }

    /**
     * 电催作业-个人案件池-影像材料查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-个人案件池-影像材料查看")
    @PostMapping("/tel/personal/supplementImg/get")
    public PersonInfoResponse getTelPersonalSupplementImgAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                   @ApiIgnore @CurrentOperator UserModel userModel,
                                                                   @ApiIgnore HttpServletRequest servletRequest) {
        String caseNumber = req.getCaseNumber();
        if (StringUtils.isBlank(caseNumber)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没有权限操作该客户！");
        }

        req.setAttribute(PersonalInfoAttributeEnum.supplementImg.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.TEL);

        return caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
    }

    /**
     * 电催作业-团队案件池-邮箱查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-团队案件池-邮箱查看")
    @PostMapping("/tel/team/email/get")
    public PersonInfoResponse getTelTeamEmailAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                       @ApiIgnore @CurrentOperator UserModel userModel,
                                                       @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.email.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.TEL);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 电催作业-团队案件池-证件号码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-团队案件池-证件号码查看")
    @PostMapping("/tel/team/idCard/get")
    public PersonInfoResponse getTelTeamIdCardAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                        @ApiIgnore @CurrentOperator UserModel userModel,
                                                        @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.idCard.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.TEL);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 电催作业-团队案件池-证件地址查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-团队案件池-证件地址查看")
    @PostMapping("/tel/team/identAddress/get")
    public PersonInfoResponse getTelTeamIdentAddressAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                              @ApiIgnore @CurrentOperator UserModel userModel,
                                                              @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.identAddress.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.TEL);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 电催作业-团队案件池-公司名称查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-团队案件池-公司名称查看")
    @PostMapping("/tel/team/companyName/get")
    public PersonInfoResponse getTelTeamCompanyNameAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                             @ApiIgnore @CurrentOperator UserModel userModel,
                                                             @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.companyName.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.TEL);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 电催作业-团队案件池-卡信息明码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-团队案件池-卡信息明码查看")
    @PostMapping("/tel/team/cardNo/get")
    public PersonInfoResponse getTelTeamCardNoAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                        @ApiIgnore @CurrentOperator UserModel userModel,
                                                        @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.cardNo.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.TEL);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 电催作业-团队案件池-号码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-团队案件池-号码查看")
    @PostMapping("/tel/team/contactPhone/get")
    public PersonInfoResponse getTelTeamContactPhoneAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                              @ApiIgnore @CurrentOperator UserModel userModel,
                                                              @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.contactPhone.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.TEL);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 电催作业-团队案件池-号码查看(红停)
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-团队案件池-号码查看(红停)")
    @PostMapping("/tel/team/contactRedStopPhone/get")
    public PersonInfoResponse getTelTeamContactRedStopPhoneAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                     @ApiIgnore @CurrentOperator UserModel userModel,
                                                                     @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.contactRedStopPhone.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.TEL);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 电催作业-团队案件池-影像材料查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-团队案件池-影像材料查看")
    @PostMapping("/tel/team/supplementImg/get")
    public PersonInfoResponse getTelTeamSupplementImgAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                               @ApiIgnore @CurrentOperator UserModel userModel,
                                                               @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.supplementImg.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.TEL);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 电催作业-出催案件池-卡信息明码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-出催案件池-卡信息明码查看")
    @PostMapping("/tel/out/cardNo/get")
    public PersonInfoResponse getTelOutCardNoAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                       @ApiIgnore @CurrentOperator UserModel userModel,
                                                       @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.cardNo.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.TEL);
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 电催作业-出催案件池-影像材料查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-出催案件池-影像材料查看")
    @PostMapping("/tel/out/supplementImg/get")
    public PersonInfoResponse getTelOutSupplementImgAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                              @ApiIgnore @CurrentOperator UserModel userModel,
                                                              @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.supplementImg.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.TEL);
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 电催作业-全部案件池-邮箱查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-全部案件池-邮箱查看")
    @PostMapping("/tel/all/email/get")
    public PersonInfoResponse getTelAllEmailAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                      @ApiIgnore @CurrentOperator UserModel userModel,
                                                      @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.email.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 电催作业-全部案件池-证件号码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-全部案件池-证件号码查看")
    @PostMapping("/tel/all/idCard/get")
    public PersonInfoResponse getTelAllIdCardAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                       @ApiIgnore @CurrentOperator UserModel userModel,
                                                       @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.idCard.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 电催作业-全部案件池-证件地址查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-全部案件池-证件地址查看")
    @PostMapping("/tel/all/identAddress/get")
    public PersonInfoResponse getTelAllIdentAddressAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                             @ApiIgnore @CurrentOperator UserModel userModel,
                                                             @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.identAddress.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 电催作业-全部案件池-公司名称查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-全部案件池-公司名称查看")
    @PostMapping("/tel/all/companyName/get")
    public PersonInfoResponse getTelAllCompanyNameAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                            @ApiIgnore @CurrentOperator UserModel userModel,
                                                            @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.companyName.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 电催作业-全部案件池-卡信息明码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-全部案件池-卡信息明码查看")
    @PostMapping("/tel/all/cardNo/get")
    public PersonInfoResponse getTelAllCardNoAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                       @ApiIgnore @CurrentOperator UserModel userModel,
                                                       @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.cardNo.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 电催作业-全部案件池-号码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-全部案件池-号码查看")
    @PostMapping("/tel/all/contactPhone/get")
    public PersonInfoResponse getTelAllContactPhoneAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                             @ApiIgnore @CurrentOperator UserModel userModel,
                                                             @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.contactPhone.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 电催作业-全部案件池-号码查看(红停)
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-全部案件池-号码查看(红停)")
    @PostMapping("/tel/all/contactRedStopPhone/get")
    public PersonInfoResponse getTelAllContactRedStopPhoneAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                    @ApiIgnore @CurrentOperator UserModel userModel,
                                                                    @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.contactRedStopPhone.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 电催作业-全部案件池-影像材料查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("电催作业-全部案件池-影像材料查看")
    @PostMapping("/tel/all/supplementImg/get")
    public PersonInfoResponse getTelAllSupplementImgAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                              @ApiIgnore @CurrentOperator UserModel userModel,
                                                              @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.supplementImg.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 委外作业-个人案件池-邮箱查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("委外作业-个人案件池-邮箱查看")
    @PostMapping("/outer/personal/email/get")
    public PersonInfoResponse getOuterPersonalEmailAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                             @ApiIgnore @CurrentOperator UserModel userModel,
                                                             @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.email.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.OUTER);
        return caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
    }

    /**
     * 委外作业-个人案件池-证件号码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("委外作业-个人案件池-证件号码查看")
    @PostMapping("/outer/personal/idCard/get")
    public PersonInfoResponse getOuterPersonalIdCardAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                              @ApiIgnore @CurrentOperator UserModel userModel,
                                                              @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.idCard.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.OUTER);
        return caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
    }

    /**
     * 委外作业-个人案件池-证件地址查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("委外作业-个人案件池-证件地址查看")
    @PostMapping("/outer/personal/identAddress/get")
    public PersonInfoResponse getOuterPersonalIdentAddressAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                    @ApiIgnore @CurrentOperator UserModel userModel,
                                                                    @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.identAddress.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.OUTER);
        return caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
    }

    /**
     * 委外作业-个人案件池-公司名称查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("委外作业-个人案件池-公司名称查看")
    @PostMapping("/outer/personal/companyName/get")
    public PersonInfoResponse getOuterPersonalCompanyNameAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                   @ApiIgnore @CurrentOperator UserModel userModel,
                                                                   @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.companyName.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.OUTER);
        return caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
    }

    /**
     * 委外作业-个人案件池-卡信息明码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("委外作业-个人案件池-卡信息明码查看")
    @PostMapping("/outer/personal/cardNo/get")
    public PersonInfoResponse getOuterPersonalCardNoAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                              @ApiIgnore @CurrentOperator UserModel userModel,
                                                              @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.cardNo.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.OUTER);
        return caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
    }

    /**
     * 委外作业-个人案件池-号码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("委外作业-个人案件池-号码查看")
    @PostMapping("/outer/personal/contactPhone/get")
    public PersonInfoResponse getOuterPersonalContactPhoneAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                    @ApiIgnore @CurrentOperator UserModel userModel,
                                                                    @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.contactPhone.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.OUTER);
        return caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
    }

    /**
     * 委外作业-个人案件池-影像材料查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("委外作业-个人案件池-影像材料查看")
    @PostMapping("/outer/personal/supplementImg/get")
    public PersonInfoResponse getOuterPersonalSupplementImgAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                     @ApiIgnore @CurrentOperator UserModel userModel,
                                                                     @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.supplementImg.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.OUTER);
        return caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
    }

    /**
     * 委外作业-团队案件池-邮箱查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("委外作业-团队案件池-邮箱查看")
    @PostMapping("/outer/team/email/get")
    public PersonInfoResponse getOuterTeamEmailAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                         @ApiIgnore @CurrentOperator UserModel userModel,
                                                         @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.email.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.OUTER);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 委外作业-团队案件池-证件号码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("委外作业-团队案件池-证件号码查看")
    @PostMapping("/outer/team/idCard/get")
    public PersonInfoResponse getOuterTeamIdCardAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                          @ApiIgnore @CurrentOperator UserModel userModel,
                                                          @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.idCard.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.OUTER);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 委外作业-团队案件池-证件地址查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("委外作业-团队案件池-证件地址查看")
    @PostMapping("/outer/team/identAddress/get")
    public PersonInfoResponse getOuterTeamIdentAddressAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                @ApiIgnore @CurrentOperator UserModel userModel,
                                                                @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.identAddress.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.OUTER);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 委外作业-团队案件池-公司名称查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("委外作业-团队案件池-公司名称查看")
    @PostMapping("/outer/team/companyName/get")
    public PersonInfoResponse getOuterTeamCompanyNameAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                               @ApiIgnore @CurrentOperator UserModel userModel,
                                                               @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.companyName.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.OUTER);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 委外作业-团队案件池-卡信息明码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("委外作业-团队案件池-卡信息明码查看")
    @PostMapping("/outer/team/cardNo/get")
    public PersonInfoResponse getOuterTeamCardNoAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                          @ApiIgnore @CurrentOperator UserModel userModel,
                                                          @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.cardNo.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.OUTER);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 委外作业-团队案件池-号码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("委外作业-团队案件池-号码查看")
    @PostMapping("/outer/team/contactPhone/get")
    public PersonInfoResponse getOuterTeamContactPhoneAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                @ApiIgnore @CurrentOperator UserModel userModel,
                                                                @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.contactPhone.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.OUTER);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 委外作业-团队案件池-号码查看(红停)
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("委外作业-团队案件池-号码查看(红停)")
    @PostMapping("/outer/team/contactRedStopPhone/get")
    public PersonInfoResponse getOuterTeamContactRedStopPhoneAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                       @ApiIgnore @CurrentOperator UserModel userModel,
                                                                       @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.contactRedStopPhone.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.OUTER);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 委外作业-团队案件池-影像材料查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("委外作业-团队案件池-影像材料查看")
    @PostMapping("/outer/team/supplementImg/get")
    public PersonInfoResponse getOuterTeamSupplementImgAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                 @ApiIgnore @CurrentOperator UserModel userModel,
                                                                 @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.supplementImg.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.OUTER);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 调解作业-个人案件池-邮箱查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("调解作业-个人案件池-邮箱查看")
    @PostMapping("/med/personal/email/get")
    public PersonInfoResponse getMedPersonalEmailAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                           @ApiIgnore @CurrentOperator UserModel userModel,
                                                           @ApiIgnore HttpServletRequest servletRequest) {

        req.setAttribute(PersonalInfoAttributeEnum.email.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.MEDIATION);
        return caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
    }

    /**
     * 调解作业-个人案件池-证件号码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("调解作业-个人案件池-证件号码查看")
    @PostMapping("/med/personal/idCard/get")
    public PersonInfoResponse getMedPersonalIdCardAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                            @ApiIgnore @CurrentOperator UserModel userModel,
                                                            @ApiIgnore HttpServletRequest servletRequest) {

        req.setAttribute(PersonalInfoAttributeEnum.idCard.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.MEDIATION);
        return caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
    }

    /**
     * 调解作业-个人案件池-证件地址查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("调解作业-个人案件池-证件地址查看")
    @PostMapping("/med/personal/identAddress/get")
    public PersonInfoResponse getMedPersonalIdentAddressAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                  @ApiIgnore @CurrentOperator UserModel userModel,
                                                                  @ApiIgnore HttpServletRequest servletRequest) {

        req.setAttribute(PersonalInfoAttributeEnum.identAddress.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.MEDIATION);
        return caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
    }

    /**
     * 调解作业-个人案件池-公司名称查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("调解作业-个人案件池-公司名称查看")
    @PostMapping("/med/personal/companyName/get")
    public PersonInfoResponse getMedPersonalCompanyNameAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                 @ApiIgnore @CurrentOperator UserModel userModel,
                                                                 @ApiIgnore HttpServletRequest servletRequest) {

        req.setAttribute(PersonalInfoAttributeEnum.companyName.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.MEDIATION);
        return caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
    }

    /**
     * 调解作业-个人案件池-号码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("调解作业-个人案件池-号码查看")
    @PostMapping("/med/personal/contactPhone/get")
    public PersonInfoResponse getMedPersonalContactPhoneAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                  @ApiIgnore @CurrentOperator UserModel userModel,
                                                                  @ApiIgnore HttpServletRequest servletRequest) {

        req.setAttribute(PersonalInfoAttributeEnum.contactPhone.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.MEDIATION);
        return caseSensitiveService.getCaseAttributeAuthPersonal(req, userModel);
    }

    /**
     * 调解作业-个人案件池-协商还款新增
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<ConsultRepaymentAddResp
     */
    @ApiOperation("调解作业-个人案件池-协商还款新增")
    @PostMapping("/med/personal/consult/repayment/add")
    public CommonResult<ConsultRepaymentAddResp> addConsultRepaymentWhenPersonal(@Valid @RequestBody ConsultRepaymentAddReq req,
                                                                                 @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.addConsultRepayment(req);
    }

    /**
     * 调解作业-个人案件池-协商还款自动计算信息查询接口
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<ConsultRepaymentAutoCalculateResp>
     */
    @ApiOperation("调解作业-个人案件池-协商还款自动计算信息查询接口")
    @PostMapping("/med/personal/consult/repayment/autoCalculate")
    public CommonResult<ConsultRepaymentAutoCalculateResp> calculateConsultRepaymentWhenMedPersonal(@Valid @RequestBody ConsultRepaymentAutoCalculateReq req,
                                                                                                    @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.calculateConsultRepayment(req);
    }

    /**
     * 调解作业-个人案件池-协商还款更新
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<ConsultRepaymentUpdateResp>
     */
    @ApiOperation("调解作业-个人案件池-协商还款更新")
    @PostMapping("/med/personal/consult/repayment/update")
    public CommonResult<ConsultRepaymentUpdateResp> updateConsultRepaymentWhenPersonal(@Valid @RequestBody ConsultRepaymentUpdateReq req,
                                                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.updateConsultRepayment(req);
    }

    /**
     * 调解作业-个人案件池-协商还款详情
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<ConsultRepaymentGetResp>
     */
    @ApiOperation("调解作业-个人案件池-协商还款详情")
    @PostMapping("/med/personal/consult/repayment/get")
    public CommonResult<ConsultRepaymentGetResp> getConsultRepaymentWhenPersonal(@Valid @RequestBody ConsultRepaymentGetReq req,
                                                                                 @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.getConsultRepayment(req);
    }

    /**
     * 调解作业-团队案件池-邮箱查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("调解作业-团队案件池-邮箱查看")
    @PostMapping("/med/team/email/get")
    public PersonInfoResponse getMedTeamEmailAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                       @ApiIgnore @CurrentOperator UserModel userModel,
                                                       @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.email.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.MEDIATION);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 调解作业-团队案件池-证件号码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("调解作业-团队案件池-证件号码查看")
    @PostMapping("/med/team/idCard/get")
    public PersonInfoResponse getMedTeamIdCardAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                        @ApiIgnore @CurrentOperator UserModel userModel,
                                                        @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.idCard.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.MEDIATION);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 调解作业-团队案件池-证件地址查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("调解作业-团队案件池-证件地址查看")
    @PostMapping("/med/team/identAddress/get")
    public PersonInfoResponse getMedTeamIdentAddressAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                              @ApiIgnore @CurrentOperator UserModel userModel,
                                                              @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.identAddress.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.MEDIATION);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 调解作业-团队案件池-公司名称查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("调解作业-团队案件池-公司名称查看")
    @PostMapping("/med/team/companyName/get")
    public PersonInfoResponse getMedTeamCompanyNameAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                             @ApiIgnore @CurrentOperator UserModel userModel,
                                                             @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.companyName.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.MEDIATION);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 调解作业-团队案件池-号码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("调解作业-团队案件池-号码查看")
    @PostMapping("/med/team/contactPhone/get")
    public PersonInfoResponse getMedTeamContactPhoneAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                              @ApiIgnore @CurrentOperator UserModel userModel,
                                                              @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.contactPhone.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.MEDIATION);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 调解作业-团队案件池-号码查看(红停)
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("调解作业-团队案件池-号码查看(红停)")
    @PostMapping("/med/team/contactRedStopPhone/get")
    public PersonInfoResponse getMedTeamContactRedStopPhoneAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                     @ApiIgnore @CurrentOperator UserModel userModel,
                                                                     @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.contactRedStopPhone.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        req.setRuleCategory(RuleCategory.MEDIATION);
        return caseSensitiveService.getCaseAttributeAuthTeam(req, userModel);
    }

    /**
     * 调解作业-团队案件池-协商还款新增
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<ConsultRepaymentAddResp
     */
    @ApiOperation("调解作业-团队案件池-协商还款新增")
    @PostMapping("/med/team/consult/repayment/add")
    public CommonResult<ConsultRepaymentAddResp> addConsultRepaymentWhenMedTeam(@Valid @RequestBody ConsultRepaymentAddReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.addConsultRepayment(req);
    }

    /**
     * 调解作业-团队案件池-协商还款自动计算信息查询接口
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<ConsultRepaymentAutoCalculateResp>
     */
    @ApiOperation("调解作业-团队案件池-协商还款自动计算信息查询接口")
    @PostMapping("/med/team/consult/repayment/autoCalculate")
    public CommonResult<ConsultRepaymentAutoCalculateResp> calculateConsultRepaymentWhenMedTeam(@Valid @RequestBody ConsultRepaymentAutoCalculateReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.calculateConsultRepayment(req);
    }

    /**
     * 调解作业-团队案件池-协商还款更新
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<ConsultRepaymentUpdateResp>
     */
    @ApiOperation("调解作业-团队案件池-协商还款更新")
    @PostMapping("/med/team/consult/repayment/update")
    public CommonResult<ConsultRepaymentUpdateResp> updateConsultRepaymentWhenMedTeam(@Valid @RequestBody ConsultRepaymentUpdateReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.updateConsultRepayment(req);
    }

    /**
     * 调解作业-团队案件池-协商还款详情
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<ConsultRepaymentGetResp>
     */
    @ApiOperation("调解作业-团队案件池-协商还款详情")
    @PostMapping("/med/team/consult/repayment/get")
    public CommonResult<ConsultRepaymentGetResp> getConsultRepaymentWhenMedTeam(@Valid @RequestBody ConsultRepaymentGetReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.getConsultRepayment(req);
    }

    /**
     * 调解作业-全部案件池-邮箱查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("调解作业-全部案件池-邮箱查看")
    @PostMapping("/med/all/email/get")
    public PersonInfoResponse getMedAllEmailAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                      @ApiIgnore @CurrentOperator UserModel userModel,
                                                      @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.email.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 调解作业-全部案件池-证件号码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("调解作业-全部案件池-证件号码查看")
    @PostMapping("/med/all/idCard/get")
    public PersonInfoResponse getMedAllIdCardAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                       @ApiIgnore @CurrentOperator UserModel userModel,
                                                       @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.idCard.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 调解作业-全部案件池-证件地址查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("调解作业-全部案件池-证件地址查看")
    @PostMapping("/med/all/identAddress/get")
    public PersonInfoResponse getMedAllIdentAddressAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                             @ApiIgnore @CurrentOperator UserModel userModel,
                                                             @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.identAddress.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 调解作业-全部案件池-公司名称查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("调解作业-全部案件池-公司名称查看")
    @PostMapping("/med/all/companyName/get")
    public PersonInfoResponse getMedAllCompanyNameAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                            @ApiIgnore @CurrentOperator UserModel userModel,
                                                            @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.companyName.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 调解作业-全部案件池-号码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("调解作业-全部案件池-号码查看")
    @PostMapping("/med/all/contactPhone/get")
    public PersonInfoResponse getMedAllContactPhoneAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                             @ApiIgnore @CurrentOperator UserModel userModel,
                                                             @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.contactPhone.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 综合管理-综合查询-邮箱查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("综合管理-综合查询-邮箱查看")
    @PostMapping("/synthesize/email/get")
    public PersonInfoResponse getSynthesizeEmailAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                          @ApiIgnore @CurrentOperator UserModel userModel,
                                                          @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.email.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 综合管理-综合查询-证件号码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("综合管理-综合查询-证件号码查看")
    @PostMapping("/synthesize/idCard/get")
    public PersonInfoResponse getSynthesizeIdCardAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                           @ApiIgnore @CurrentOperator UserModel userModel,
                                                           @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.idCard.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 综合管理-综合查询-证件地址查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("综合管理-综合查询-证件地址查看")
    @PostMapping("/synthesize/identAddress/get")
    public PersonInfoResponse getSynthesizeIdentAddressAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                 @ApiIgnore @CurrentOperator UserModel userModel,
                                                                 @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.identAddress.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 综合管理-综合查询-公司名称查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("综合管理-综合查询-公司名称查看")
    @PostMapping("/synthesize/companyName/get")
    public PersonInfoResponse getSynthesizeCompanyNameAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                @ApiIgnore @CurrentOperator UserModel userModel,
                                                                @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.companyName.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 综合管理-综合查询-卡信息明码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("综合管理-综合查询-卡信息明码查看")
    @PostMapping("/synthesize/cardNo/get")
    public PersonInfoResponse getSynthesizeCardNoAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                           @ApiIgnore @CurrentOperator UserModel userModel,
                                                           @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.cardNo.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 综合管理-综合查询-号码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("综合管理-综合查询-号码查看")
    @PostMapping("/synthesize/contactPhone/get")
    public PersonInfoResponse getSynthesizeContactPhoneAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                 @ApiIgnore @CurrentOperator UserModel userModel,
                                                                 @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.contactPhone.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 综合管理-综合查询-号码查看(红停)
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("综合管理-综合查询-号码查看(红停)")
    @PostMapping("/synthesize/contactRedStopPhone/get")
    public PersonInfoResponse getSynthesizeContactRedStopPhoneAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                        @ApiIgnore @CurrentOperator UserModel userModel,
                                                                        @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.contactRedStopPhone.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 综合管理-综合查询-影像材料查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("综合管理-综合查询-影像材料查看")
    @PostMapping("/synthesize/supplementImg/get")
    public PersonInfoResponse getSynthesizeSupplementImgAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                  @ApiIgnore @CurrentOperator UserModel userModel,
                                                                  @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.supplementImg.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 呼入处理-进线列表-邮箱查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("呼入处理-进线列表-邮箱查看")
    @PostMapping("/inbound/email/get")
    public PersonInfoResponse getInboundEmailAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                       @ApiIgnore @CurrentOperator UserModel userModel,
                                                       @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.email.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 呼入处理-进线列表-证件号码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("呼入处理-进线列表-证件号码查看")
    @PostMapping("/inbound/idCard/get")
    public PersonInfoResponse getInboundIdCardAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                        @ApiIgnore @CurrentOperator UserModel userModel,
                                                        @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.idCard.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 呼入处理-进线列表-证件地址查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("呼入处理-进线列表-证件地址查看")
    @PostMapping("/inbound/identAddress/get")
    public PersonInfoResponse getInboundIdentAddressAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                              @ApiIgnore @CurrentOperator UserModel userModel,
                                                              @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.identAddress.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 呼入处理-进线列表-公司名称查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("呼入处理-进线列表-公司名称查看")
    @PostMapping("/inbound/companyName/get")
    public PersonInfoResponse getInboundCompanyNameAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                             @ApiIgnore @CurrentOperator UserModel userModel,
                                                             @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.companyName.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 呼入处理-进线列表-卡信息明码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("呼入处理-进线列表-卡信息明码查看")
    @PostMapping("/inbound/cardNo/get")
    public PersonInfoResponse getInboundCardNoAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                        @ApiIgnore @CurrentOperator UserModel userModel,
                                                        @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.cardNo.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 呼入处理-进线列表-号码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("呼入处理-进线列表-号码查看")
    @PostMapping("/inbound/contactPhone/get")
    public PersonInfoResponse getInboundContactPhoneAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                              @ApiIgnore @CurrentOperator UserModel userModel,
                                                              @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.contactPhone.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 呼入处理-进线列表-影像材料查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("呼入处理-进线列表-影像材料查看")
    @PostMapping("/inbound/supplementImg/get")
    public PersonInfoResponse getInboundSupplementImgAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                               @ApiIgnore @CurrentOperator UserModel userModel,
                                                               @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.supplementImg.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 委外管理-委外待分配池-卡信息明码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("委外管理-委外待分配池-卡信息明码查看")
    @PostMapping("/outer/manage/wait/cardNo/get")
    public PersonInfoResponse getOuterManageWaitCardNoAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                @ApiIgnore @CurrentOperator UserModel userModel,
                                                                @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.cardNo.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

    /**
     * 委外管理-委外客户列表-卡信息明码查看
     *
     * @param req            req
     * @param userModel      userModel
     * @param servletRequest servletRequest
     * @return PersonInfoResponse
     */
    @ApiOperation("委外管理-委外客户列表-卡信息明码查看")
    @PostMapping("/outer/manage/case/cardNo/get")
    public PersonInfoResponse getOuterManageCaseCardNoAttribute(@RequestBody @Valid CaseSensitiveReq req,
                                                                @ApiIgnore @CurrentOperator UserModel userModel,
                                                                @ApiIgnore HttpServletRequest servletRequest) {
        req.setAttribute(PersonalInfoAttributeEnum.cardNo.name());
        req.setClientIp(AddressUtils.getIpAddr(servletRequest));
        return caseSensitiveService.getCaseAttributeNoAuth(req, userModel);
    }

}
