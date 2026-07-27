package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.AddAdjustTypeRequest;
import cn.fintecher.fplms.service.model.request.FindAllTypeRequest;
import cn.fintecher.fplms.service.model.request.ModifyAdjustTypeRequest;
import cn.fintecher.fplms.service.model.response.CaseAdjustTypeResponse;
import cn.fintecher.fplms.service.service.CaseAdjustTypeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * @Auther: xiaqun
 * @Description: 案件调整类型相关接口
 * @Date: 9:56 上午 2020/11/20
 */

@RestController
@RequestMapping("/api/caseAdjustType")
@Api(value = "案件调整类型相关接口")
public class CaseAdjustTypeController {
    private static final Logger log = LoggerFactory.getLogger(CaseAdjustTypeController.class);

    @Autowired
    private CaseAdjustTypeService caseAdjustTypeService;

    /**
     * 新增案件调整类型
     */
    @PostMapping("/addAdjustType")
    @ApiOperation(value = "新增案件调整类型", notes = "新增案件调整类型")
    public ResponseEntity<Void> addAdjustType(@Validated @RequestBody AddAdjustTypeRequest request,
                                              @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to add adjust type,{}", request);
        caseAdjustTypeService.addAdjustType(request, userModel);
        return ResponseEntity.ok().build();
    }

    /**
     * 修改案件调整类型
     */
    @PutMapping("/modifyAdjustType")
    @ApiOperation(value = "修改案件调整类型", notes = "修改案件调整类型")
    public ResponseEntity<Void> modifyAdjustType(@RequestBody ModifyAdjustTypeRequest request,
                                                 @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to modify adjust type,{}", request);
        caseAdjustTypeService.modifyAdjustType(request, userModel);
        return ResponseEntity.ok().build();
    }

    /**
     * 分页查询案件调整类型
     */
    @GetMapping("/findAllTypes")
    @ApiOperation(value = "分页查询案件调整类型", notes = "分页查询案件调整类型")
    public ResponseEntity<Page<CaseAdjustTypeResponse>> findAllTypes(FindAllTypeRequest request,
                                                                     Pageable pageable,
                                                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to find all types,{}", request);
        request.setTenantCode(userModel.getSelectTenantCode());//从userModel中获取"默认租户编号"
        Page<CaseAdjustTypeResponse> page = caseAdjustTypeService.findAllTypes(request, pageable);
        return ResponseEntity.ok().body(page);
    }

    /**
     * 查询所有生效的案件调整类型
     */
    @GetMapping("/getEffectTypes")
    @ApiOperation(value = "查询所有生效的案件调整类型", notes = "查询所有生效的案件调整类型")
    public ResponseEntity<List<CaseAdjustTypeResponse>> getEffectTypes(@ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to get effect types");
        List<CaseAdjustTypeResponse> list = caseAdjustTypeService.getEffectTypes(userModel);
        return ResponseEntity.ok().body(list);
    }

}
