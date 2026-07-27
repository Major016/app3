package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.response.CaseApplyHistoryResponse;
import cn.fintecher.fplms.service.model.response.EntityIdStrategyConfigLogResponse;
import cn.fintecher.fplms.service.model.response.EntityIdStrategyConfigResponse;
import cn.fintecher.fplms.service.model.response.EntityStrategyFieldModel;
import cn.fintecher.fplms.service.model.request.EntityIdStrategyConfigRequest;
import cn.fintecher.fplms.service.model.request.EntityIdStrategyConfigSearchRequest;
import cn.fintecher.fplms.service.model.request.EntityIdStrategyLogRequest;
import cn.fintecher.fplms.service.model.request.EntityIdStrategyStateUpdateRequest;
import cn.fintecher.fplms.service.service.CaseApplyRecordService;
import cn.fintecher.fplms.service.service.EntityIdStrategyConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/11/18 9:45
 */
@RestController
@RequestMapping("/api/entityIdStrategyConfigController")
@Api(value = "策略管理-实体ID策略")
public class EntityIdStrategyConfigController {
    private static final Logger logger = LoggerFactory.getLogger(EntityIdStrategyConfigController.class);

    @Autowired
    private EntityIdStrategyConfigService entityIdStrategyConfigService;

    @Autowired
    private CaseApplyRecordService caseApplyRecordService;

    @ApiOperation(value = "策略管理-查询实体ID策略", notes = "策略管理-查询实体ID策略")
    @GetMapping(value = "/getEntityIdStrategyConfigList")
    public ResponseEntity<Page<EntityIdStrategyConfigResponse>> getEntityIdStrategyConfigList(EntityIdStrategyConfigSearchRequest entityIdStrategyConfigSearchRequest,
                                                                                              @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        logger.debug("REST request to getEntityIdStrategyConfigList : {}", entityIdStrategyConfigSearchRequest);
//        Page<EntityIdStrategyConfigResponse> strategyConfigPage = entityIdStrategyConfigService.getEntityIdStrategyConfigList(entityIdStrategyConfigSearchRequest, userModel, pageable);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "保存实体ID策略", notes = "保存实体ID策略")
    @PostMapping(value = "/saveEntityIdStrategyConfig")
    public ResponseEntity<Void> saveEntityIdStrategyConfig(@ApiParam() @RequestBody EntityIdStrategyConfigRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to saveEntityIdStrategyConfig : {}", request);
//        entityIdStrategyConfigService.saveEntityIdStrategyConfig(request, userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "查询出一条实体ID策略，用作查看或编辑", notes = "查询出一条实体ID策略，用作查看或编辑")
    @GetMapping(value = "/findEntityIdStrategyConfigById")
    public ResponseEntity<EntityIdStrategyConfigResponse> findEntityIdStrategyConfigById(EntityIdStrategyLogRequest request, @ApiIgnore UserModel userModel) {
        logger.debug("REST request to findEntityIdStrategyConfigById : {}", "");
//        EntityIdStrategyConfigResponse entityIdStrategyConfigById = entityIdStrategyConfigService.findEntityIdStrategyConfigById(request.getId(), userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "策略管理-查询实体ID策略修改日志", notes = "策略管理-查询实体ID策略修改日志")
    @GetMapping(value = "/getEntityIdStrategyConfigLogList")
    public ResponseEntity<Page<EntityIdStrategyConfigLogResponse>> getEntityIdStrategyConfigLogList(EntityIdStrategyLogRequest request, @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        logger.debug("REST request to getEntityIdStrategyConfigLogList : {}", request);
//        Page<EntityIdStrategyConfigLogResponse> strategyConfigLogPage = entityIdStrategyConfigService.getEntityIdStrategyConfigLogList(request.getId(), userModel, pageable);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "策略管理-查询实体ID策略审批通过的修改日志", notes = "策略管理-查询实体ID策略审批通过的修改日志")
    @GetMapping(value = "/getEntityIdStrategyConfigPassLogList")
    public ResponseEntity<Page<EntityIdStrategyConfigLogResponse>> getEntityIdStrategyConfigPassLogList(EntityIdStrategyLogRequest request, @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        logger.debug("REST request to getEntityIdStrategyConfigLogList : {}", request);
//        Page<EntityIdStrategyConfigLogResponse> strategyConfigLogPage = entityIdStrategyConfigService.getEntityIdStrategyConfigPassLogList(request.getId(), userModel, pageable);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "实体ID策略启用，停用", notes = "实体ID策略启用，停用")
    @PostMapping(value = "/updateEntityIdStrategyConfigState")
    public ResponseEntity<Void> updateEntityIdStrategyConfigState(EntityIdStrategyStateUpdateRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to updateEntityIdStrategyConfigState : {}", request);
//        entityIdStrategyConfigService.updateEntityIdStrategyConfigState(request, userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "查询实体ID策略审批记录", notes = "查询实体ID策略审批记录")
    @GetMapping(value = "/findEntityIdStrategyConfigRecordHistory")
    public ResponseEntity<List<CaseApplyHistoryResponse>> findEntityIdStrategyConfigRecordHistory(EntityIdStrategyLogRequest request, @ApiIgnore UserModel userModel) {
        return null;
    }

    @ApiOperation(value = "获取支持的实体ID策略字段", notes = "获取支持的实体ID策略字段")
    @GetMapping(value = "/getEntityFields")
    public ResponseEntity<List<EntityStrategyFieldModel>> getEntityFields(@ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to getEntityFields");
        List<EntityStrategyFieldModel> modelList = entityIdStrategyConfigService.getEntityFields(userModel);
        return ResponseEntity.ok(modelList);
    }

    @ApiOperation(value = "查询出一条实体ID策略的修改日志，用作查看", notes = "查询出一条实体ID策略的修改日志，用作查看")
    @GetMapping(value = "/findEntityIdStrategyConfigLogById")
    public ResponseEntity<EntityIdStrategyConfigResponse> findEntityIdStrategyConfigLogById(EntityIdStrategyLogRequest request, @ApiIgnore UserModel userModel) {
        logger.debug("REST request to findEntityIdStrategyConfigById : {}", "");
//        EntityIdStrategyConfigResponse entityIdStrategyConfigById = entityIdStrategyConfigService.findEntityIdStrategyConfigLogById(request.getId(), userModel);
        return ResponseEntity.ok().body(null);
    }
}
