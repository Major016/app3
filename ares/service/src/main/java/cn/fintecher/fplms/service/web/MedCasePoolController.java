package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.caseinfo.MedAllCasePoolReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.MedNextCasePoolReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.MedPersonalCasePoolReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.MedTeamCasePoolReq;
import cn.caijiajia.aresplus.dto.resp.MedCasePoolNextResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.MedAllCasePoolResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.MedPersonalCasePoolResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.MedTeamCasePoolResp;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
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
@RequestMapping("/api")
public class MedCasePoolController {
    @Resource
    private CaseInfoFeignClient caseInfoFeignClient;

    /**
     * 查询调解个人案件池
     *
     * @param req       req
     * @param userModel userModel
     * @return PageResponse<MedPersonalCasePoolResp>
     */
    @ApiOperation(value = "查询调解个人案件池", notes = "查询调解个人案件池")
    @PostMapping(value = "/med/personalCasePool")
    public PageResponse<MedPersonalCasePoolResp> personalCasePool(@RequestBody MedPersonalCasePoolReq req,
                                                                  @ApiIgnore @CurrentOperator UserModel userModel) {
        return caseInfoFeignClient.queryMedPersonalCasePool(req, userModel.getToken());
    }

    /**
     * 调解团队案件池
     *
     * @param req       req
     * @param userModel userModel
     * @return PageResponse<MedTeamCasePoolResp>
     */
    @ApiOperation(value = "查询团队案件池", notes = "查询团队案件信息")
    @PostMapping(value = "/med/teamCasePool")
    public PageResponse<MedTeamCasePoolResp> queryMedTeamCasePool(@RequestBody MedTeamCasePoolReq req,
                                                                  @ApiIgnore @CurrentOperator UserModel userModel) {
        return caseInfoFeignClient.queryMedTeamCasePool(req, userModel.getToken());
    }

    /**
     * 调解全部案件池
     *
     * @param req       req
     * @param userModel userModel
     * @return PageResponse<MedAllCasePoolResp>
     */
    @ApiOperation(value = "查询所有案件池", notes = "查询所有案件信息")
    @PostMapping(value = "/med/allCasePool")
    public PageResponse<MedAllCasePoolResp> queryMedAllCasePool(@RequestBody MedAllCasePoolReq req,
                                                                @ApiIgnore @CurrentOperator UserModel userModel) {
        return caseInfoFeignClient.queryMedAllCasePool(req, userModel.getToken());
    }

    /**
     * 调解案件池上一个/下一个客户号
     *
     * @param req       req
     * @param userModel userModel
     * @return MedCasePoolNextResp
     */
    @ApiOperation(value = "调解案件池上一个/下一个客户号", notes = "调解案件池上一个/下一个客户号")
    @PostMapping(value = "/med/pool/next")
    public MedCasePoolNextResp queryMedCasePoolNext(@RequestBody MedNextCasePoolReq req,
                                                    @ApiIgnore @CurrentOperator UserModel userModel) {
        return caseInfoFeignClient.queryMedCasePoolNext(req, userModel.getToken());
    }

}
