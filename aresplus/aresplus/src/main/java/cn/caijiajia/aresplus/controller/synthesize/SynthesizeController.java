package cn.caijiajia.aresplus.controller.synthesize;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.synthesize.SynthesizeService;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.synthesize.CaseTurnRecordQueryRequest;
import cn.caijiajia.aresplus.dto.req.synthesize.InBoundQueryRequest;
import cn.caijiajia.aresplus.dto.req.synthesize.SynthesizeQueryReq;
import cn.caijiajia.aresplus.dto.resp.synthesize.CaseTurnQueryResponse;
import cn.caijiajia.aresplus.dto.resp.synthesize.InBoundQueryResponse;
import cn.caijiajia.aresplus.dto.resp.synthesize.SynthesizeQueryResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;

@RestController
@Api("综合查询")
public class SynthesizeController {

    @Autowired
    private SynthesizeService synthesizeService;

    /**
     * 综合查询
     *
     * @param req req
     * @return PageResponse<SynthesizeQueryResp>
     */
    @ApiModelProperty("综合查询")
    @PostMapping("/case/synthesize/casePool")
    public PageResponse<SynthesizeQueryResp> synthesizeCasePool(@Valid @RequestBody SynthesizeQueryReq req) {
        return synthesizeService.synthesizeCasePool(req);
    }

    /**
     * inbound查询
     *
     * @param inBoundQueryRequest req
     * @param userModel           userModel
     * @return PageResponse<InBoundQueryResponse>
     */
    @PostMapping("/api/synthesize/inboundQuery")
    @ApiModelProperty("inbound查询")
    public PageResponse<InBoundQueryResponse> inboundQuery(@RequestBody InBoundQueryRequest inBoundQueryRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        return synthesizeService.inboundQuery(inBoundQueryRequest, userModel);
    }

    /**
     * 综合管理案件流水查询
     *
     * @param caseTurnRecordQueryRequest req
     * @param userModel                  userModel
     * @return PageResponse<CaseTurnQueryResponse>
     */
    @ApiOperation(value = "综合管理案件流水查询", notes = "综合管理案件流水查询")
    @PostMapping(value = "/api/synthesize/queryCaseTurnRecord")
    public PageResponse<CaseTurnQueryResponse> queryCaseTurnRecord(@RequestBody CaseTurnRecordQueryRequest caseTurnRecordQueryRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        return synthesizeService.queryCaseTurnRecord(caseTurnRecordQueryRequest, userModel);
    }

}
