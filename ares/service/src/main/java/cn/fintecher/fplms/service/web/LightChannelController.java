package cn.fintecher.fplms.service.web;


import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.ChannelModifyLog;
import cn.fintecher.fplms.entity.domain.LightChannel;
import cn.fintecher.fplms.service.model.response.CaseApplyHistoryResponse;
import cn.fintecher.fplms.service.model.response.GradeResponse;
import cn.fintecher.fplms.service.model.response.LightChannelResponse;
import cn.fintecher.fplms.service.model.request.LightChannelSearchRequest;
import cn.fintecher.fplms.service.service.LightChannelServcie;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/lightChannelController")
@Api(value = "轻渠道管理")
public class LightChannelController {

    @Autowired
    private LightChannelServcie lightChannelServcie;


    @ApiOperation(value="新增渠道信息",notes = "新增渠道信息")
    @PostMapping(value = "/add")
    public ResponseEntity<Void> addQueue(@RequestBody LightChannel lightChannel, @ApiIgnore @CurrentOperator UserModel userModel){
        lightChannelServcie.add(lightChannel,userModel);
        return ResponseEntity.ok().build();
    }

    @ApiOperation(value="修改队列信息",notes = "修改队列信息")
    @PostMapping(value = "/update")
    public ResponseEntity<Void> update(@RequestBody LightChannel lightChannel, @ApiIgnore @CurrentOperator UserModel userModel){
        lightChannelServcie.update(lightChannel,userModel);
        return ResponseEntity.ok().build();
    }

    @ApiOperation(value="查看",notes = "查看")
    @GetMapping(value = "/view")
    public ResponseEntity<LightChannelResponse> view(@RequestParam Long id, @ApiIgnore @CurrentOperator UserModel userModel){
        return ResponseEntity.ok().body(lightChannelServcie.view(id));
    }

    @ApiOperation(value="审批模块查看业务详情",notes = "审批模块查看业务详情")
    @GetMapping(value = "/viewBusinessMessage")
    public ResponseEntity<LightChannelResponse> viewBusinessMessage(@RequestParam Long applyId, @ApiIgnore @CurrentOperator UserModel userModel){
        return ResponseEntity.ok().body(lightChannelServcie.viewBusinessMessage(applyId));
    }

    @ApiOperation(value="查看修改渠道信息历史",notes = "查看修改渠道信息历史")
    @GetMapping(value = "/getAllChannelHistory")
    public ResponseEntity<List<ChannelModifyLog>> getAllChannelHistory(@RequestParam Long queueId, @ApiIgnore @CurrentOperator UserModel userModel){
        return ResponseEntity.ok().body(lightChannelServcie.getAllChannelHistory(queueId));
    }

    @ApiOperation(value="停用",notes = "停用")
    @GetMapping(value = "/updateStatus")
    public ResponseEntity<Void> updateStatus(@RequestParam Long id, @ApiIgnore @CurrentOperator UserModel userModel){
        lightChannelServcie.updateStatus(id);
        return ResponseEntity.ok().build();
    }

    @ApiOperation(value = "分页查询渠道信息", notes = "分页查询渠道信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    @GetMapping(value = "/getAll")
    public ResponseEntity<Page<LightChannel>> getAll(@Valid LightChannelSearchRequest lightChannelSearchRequest, @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        BooleanBuilder booleanBuilder = lightChannelSearchRequest.generateQueryBuilder();
        return ResponseEntity.ok().body(lightChannelServcie.getAll(booleanBuilder, pageable));
    }

    @ApiOperation(value = "查询审批历史信息", notes = "查询审批历史信息")
    @GetMapping(value = "/getRecordByApplyId")
    public ResponseEntity<List<CaseApplyHistoryResponse>> getRecordByApplyId(@RequestParam Long applyId, @ApiIgnore @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok().body(lightChannelServcie.applyRecord(applyId,userModel));
    }

    @ApiOperation(value = "根据sms查询返回对应的等级", notes = "根据sms查询返回对应的等级")
    @GetMapping(value = "/getGradeById")
    public ResponseEntity<List<GradeResponse>> getGradeById(@RequestParam String typeCode) {
        List<GradeResponse> gradeResponseList = new ArrayList<>();
        GradeResponse gradeResponse1 = new GradeResponse();
        GradeResponse gradeResponse2 = new GradeResponse();
        GradeResponse gradeResponse3 = new GradeResponse();
        if("SMS".equals(typeCode)){
            gradeResponse1.setPriority("A");
            gradeResponse1.setGradeName("电话1");
            gradeResponseList.add(gradeResponse1);
            gradeResponse2.setPriority("B");
            gradeResponse2.setGradeName("电话2");
            gradeResponseList.add(gradeResponse2);
            gradeResponse3.setPriority("C");
            gradeResponse3.setGradeName("电话3");
            gradeResponseList.add(gradeResponse3);
        }
        return ResponseEntity.ok().body(gradeResponseList);
    }

}
