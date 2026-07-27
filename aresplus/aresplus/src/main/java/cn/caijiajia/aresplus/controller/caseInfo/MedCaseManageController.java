package cn.caijiajia.aresplus.controller.caseInfo;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.caseinfo.MedCaseManageService;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.caseinfo.MedAllCasePoolReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.MedNextCasePoolReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.MedPersonalCasePoolReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.MedTeamCasePoolReq;
import cn.caijiajia.aresplus.dto.resp.MedCasePoolNextResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.MedAllCasePoolResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.MedPersonalCasePoolResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.MedTeamCasePoolResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;

/**
 * 调解案件池
 *
 * @author shijianpeng
 */
@Api(value = "调解案件池")
@RestController
public class MedCaseManageController {
    @Resource
    private MedCaseManageService medCaseManageService;

    /**
     * 查询调解个人案件池
     *
     * @param req       req
     * @param userModel userModel
     * @return PageResponse<MedPersonalCasePoolResp>
     */
    @ApiOperation(value = "查询调解个人案件池", notes = "查询调解个人案件池")
    @PostMapping(value = "/case/med/personalCasePool")
    public PageResponse<MedPersonalCasePoolResp> queryMedPersonalCasePool(@RequestBody MedPersonalCasePoolReq req,
                                                                          @ApiIgnore @CurrentOperator UserModel userModel) {
        return medCaseManageService.queryMedPersonalCasePool(req, userModel);
    }

    /**
     * 查询调解团队案件池
     *
     * @param req       req
     * @param userModel userModel
     * @return PageResponse<MedTeamCasePoolResp>
     */
    @ApiOperation(value = "查询调解团队案件池", notes = "查询调解团队案件池")
    @PostMapping(value = "/case/med/teamCasePool")
    public PageResponse<MedTeamCasePoolResp> queryMedTeamCasePool(@RequestBody MedTeamCasePoolReq req,
                                                                  @ApiIgnore @CurrentOperator UserModel userModel) {
        return medCaseManageService.queryMedTeamCasePool(req, userModel);
    }

    /**
     * 查询调解所有案件池
     *
     * @param req       req
     * @param userModel userModel
     * @return PageResponse<MedAllCasePoolResp>
     */
    @ApiOperation(value = "查询调解所有案件池", notes = "查询调解所有案件池")
    @PostMapping(value = "/case/med/allCasePool")
    public PageResponse<MedAllCasePoolResp> queryMedAllCasePool(@RequestBody MedAllCasePoolReq req,
                                                                @ApiIgnore @CurrentOperator UserModel userModel) {
        return medCaseManageService.queryMedAllCaseInfo(req, userModel);
    }

    /**
     * 查询调解案件池上一个/下一个客户号
     *
     * @param req       req
     * @param userModel userModel
     * @return MedCasePoolNextResp
     */
    @ApiOperation(value = "上一个/下一个客户号", notes = "上一个/下一个客户号")
    @PostMapping(value = "/case/med/pool/next")
    public MedCasePoolNextResp queryMedCasePoolNext(@RequestBody MedNextCasePoolReq req,
                                                    @ApiIgnore @CurrentOperator UserModel userModel) {
        return medCaseManageService.queryMedCasePoolNext(req, userModel);
    }

}
