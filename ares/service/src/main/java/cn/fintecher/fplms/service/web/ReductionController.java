package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.enums.UploadType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.ReductionRuleListRequest;
import cn.fintecher.fplms.service.model.request.ReductionRuleRequest;
import cn.fintecher.fplms.service.model.response.ReductionMonthDataResponse;
import cn.fintecher.fplms.service.model.response.ReductionRuleListResponse;
import cn.fintecher.fplms.service.model.response.ReductionRuleResponse;
import cn.fintecher.fplms.service.service.reduction.ReductionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 减免(老功能，已不在使用)
 *
 * @author shijianpeng
 */
@Api(value = "减免")
@RestController
@RequestMapping("/api/reduction")
public class ReductionController {
    @Resource
    private ReductionService reductionService;

    @ApiOperation(value = "减免规则新增", notes = "减免规则新增")
    @PostMapping("/rule")
    public ResponseEntity<Void> addReductionRule(@RequestBody @Valid ReductionRuleRequest request,
                                                 @ApiIgnore @CurrentOperator UserModel userModel) {
        reductionService.addReductionRule(request, userModel);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @ApiOperation(value = "减免规则删除", notes = "减免规则删除")
    @DeleteMapping("/rule/{id:\\d+}")
    public ResponseEntity<Void> deleteReductionRule(@PathVariable Long id, @ApiIgnore @CurrentOperator UserModel userModel) {
        reductionService.deleteReductionRule(id, userModel);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @ApiOperation(value = "减免规则修改", notes = "减免规则修改")
    @PutMapping("/rule/{id:\\d+}")
    public ResponseEntity<Void> updateReductionRule(@PathVariable Long id,
                                                    @RequestBody @Valid ReductionRuleRequest request,
                                                    @ApiIgnore @CurrentOperator UserModel userModel) {
        reductionService.updateReductionRule(id, request, userModel);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @ApiOperation(value = "减免规则获取", notes = "减免规则获取")
    @GetMapping("/rule/{id:\\d+}")
    public ResponseEntity<ReductionRuleResponse> getReductionRule(@PathVariable Long id) {
        return ResponseEntity.ok(reductionService.getReductionRule(id));
    }

    @ApiOperation(value = "减免规则列表", notes = "减免规则列表")
    @PostMapping("/rule/list")
    public ResponseEntity<Page<ReductionRuleListResponse>> getReductionRuleList(@RequestBody ReductionRuleListRequest request) {
        return ResponseEntity.ok(reductionService.getReductionRuleList(request));
    }

    @ApiOperation(value = "减免月度数据上传", notes = "减免月度数据上传")
    @PostMapping("/month/data")
    public ResponseEntity<ReductionMonthDataResponse> uploadRuleMonthData(@RequestParam("file") MultipartFile file,
                                                                          @RequestParam("type") UploadType uploadType,
                                                                          @ApiIgnore @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok(reductionService.uploadRuleMonthData(file, uploadType, userModel));
    }

}
