package cn.caijiajia.collectioncore.controller.aibot;

import cn.caijiajia.collectioncore.common.req.deepspeaker.*;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.*;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.domain.enums.aibot.AiTaskDetailEnum;
import cn.caijiajia.collectioncore.service.aibot.AiTaskManagerService;
import cn.caijiajia.idaas.common.resp.vo.UserV2Vo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文件名：AiTaskManageController
 * 创建日期：2025/10/17
 * 作者：wangtianqi
 */
@RestController
@RequestMapping("/aitask/manage")
@Api(tags = "任务配置管理")
public class AiTaskManageController {

    @Autowired
    private AiTaskManagerService aiTaskManagerService;

    /**
     * 查询所有任务信息
     *
     * @param aiTaskInfoQueryReq 查询参数
     * @return 任务信息
     */
    @PostMapping("/tasks")
    @ApiOperation(value = "查询所有任务信息")
    public ResultDto<List<AiTaskInfoResp>> queryAllTaskInfos(@RequestBody(required = false) AiTaskInfoQueryReq aiTaskInfoQueryReq) {
        return ResultDto.success(aiTaskManagerService.queryAllTaskInfos(aiTaskInfoQueryReq));
    }

    /**
     * 查询租户下的根组织id
     *
     * @param aiTenantOrgReq 查询参数
     * @return 根组织id
     */
    @PostMapping("/org")
    @ApiOperation(value = "查询租户下的根组织id")
    public ResultDto<List<String>> loadOrgIdByTenant(@RequestBody AiTenantOrgReq aiTenantOrgReq) {
        if (aiTenantOrgReq == null || aiTenantOrgReq.getTenantList() == null || aiTenantOrgReq.getTenantList().isEmpty()) {
            return ResultDto.fail(500, "租户列表不能为空");
        }
        return ResultDto.success(aiTaskManagerService.queryOrgIdByTenant(aiTenantOrgReq));
    }

    /**
     * 查询组织下的坐席信息
     *
     * @param aiEmployeeReq 查询参数
     * @return 坐席信息
     */
    @PostMapping("/employees")
    @ApiOperation(value = "查询组织下的坐席信息")
    public ResultDto<List<UserV2Vo>> loadEmployeeInfoByOrgId(@RequestBody AiEmployeeReq aiEmployeeReq) {
        if (aiEmployeeReq == null || aiEmployeeReq.getOrgIdList() == null || aiEmployeeReq.getOrgIdList().isEmpty()) {
            return ResultDto.fail(500, "组织ID列表不能为空");
        }
        if(aiEmployeeReq.getPageSize() > 500) {
            return ResultDto.fail(500, "一次最多支持查询500条");
        }
        return ResultDto.success(aiTaskManagerService.loadEmployeeInfoByOrgId(aiEmployeeReq));
    }


    /**
     * 任务列表
     *
     * @param aiTaskManageListReq 查询参数
     * @return 任务列表
     */
    @PostMapping("/list")
    @ApiOperation(value = "任务列表")
    public ResultDto<PageBean<AiTaskManageListResp>> list(@RequestBody AiTaskManageListReq aiTaskManageListReq) {
        if (aiTaskManageListReq == null) {
            return ResultDto.fail(500, "请求参数不能为空");
        }
        return ResultDto.success(aiTaskManagerService.queryAiTaskManagerByPage(aiTaskManageListReq));
    }


    /**
     * 任务新建
     *
     * @param aiTaskManageCreateReq 新建参数
     * @return 新建结果
     */
    @PostMapping("/create")
    @ApiOperation(value = "任务新建")
    public ResultDto<AiTaskManagerCreatedResp> create(@Validated @RequestBody AiTaskManageCreateReq aiTaskManageCreateReq) {
        return ResultDto.success(aiTaskManagerService.createTask(aiTaskManageCreateReq));
    }

    /**
     * 任务详情
     *
     * @param taskNo 任务编号
     * @return 任务详情
     */
    @GetMapping("/detail/{taskNo}")
    @ApiOperation(value = "任务详情")
    public ResultDto<AiTaskCopyResp> queryTaskDetailByTaskNo(@PathVariable("taskNo") String taskNo) {
        if (taskNo == null || taskNo.trim().isEmpty()) {
            return ResultDto.fail(500, "任务编号不能为空");
        }
        return ResultDto.success(aiTaskManagerService.queryTaskDetailByTaskNo(taskNo));
    }

    /**
     * 任务编辑
     *
     * @param aiTaskManageEditReq 编辑参数
     * @return 编辑结果
     */
    @PostMapping("/edit")
    @ApiOperation(value = "任务编辑")
    public ResultDto<AiTaskManagerCreatedResp> edit(@Validated @RequestBody AiTaskManageEditReq aiTaskManageEditReq) {
        return ResultDto.success(aiTaskManagerService.editTask(aiTaskManageEditReq));
    }

    /**
     * 任务暂停
     *
     * @param taskNo 任务编号
     * @return 暂停结果
     */
    @GetMapping("/pause/{taskNo}")
    @ApiOperation(value = "任务暂停")
    public ResultDto<Boolean> pause(@PathVariable("taskNo") String taskNo) {
        if (taskNo == null || taskNo.trim().isEmpty()) {
            return ResultDto.fail(500, "任务编号不能为空");
        }
        return ResultDto.success(aiTaskManagerService.pause(taskNo));
    }

    /**
     * 任务重启
     *
     * @param taskNo 任务编号
     * @return 重启结果
     */
    @GetMapping("/restart/{taskNo}")
    @ApiOperation(value = "任务重启")
    public ResultDto<Boolean> restart(@PathVariable("taskNo") String taskNo) {
        if (taskNo == null || taskNo.trim().isEmpty()) {
            return ResultDto.fail(500, "任务编号不能为空");
        }
        return ResultDto.success(aiTaskManagerService.restart(taskNo));
    }


    /**
     * 任务批次列表
     *
     * @param aiTaskBatchListReq 查询参数
     * @return 任务批次列表
     */
    @PostMapping("/batchList")
    @ApiOperation(value = "任务批次列表")
    public ResultDto<PageBean<AiTaskBatchListResp>> queryTaskBatchListByTaskNo(@RequestBody AiTaskBatchListReq aiTaskBatchListReq) {
        if (aiTaskBatchListReq == null || aiTaskBatchListReq.getTaskNo() == null || aiTaskBatchListReq.getTaskNo().trim().isEmpty()) {
            return ResultDto.fail(500, "任务编号不能为空");
        }
        return ResultDto.success(aiTaskManagerService.queryTaskBatchListByTaskNo(aiTaskBatchListReq));
    }


    /**
     * 更新测试任务完成
     *
     * @param taskRecordNos 任务记录编号
     * @return 更新结果
     */
    @PostMapping("/updateTestTaskFinish")
    @ApiOperation(value = "更新测试任务完成")
    public ResultDto<Void> updateTestTaskFinish(@RequestBody List<String> taskRecordNos) {
        if (CollectionUtils.isNotEmpty(taskRecordNos)) {
            for (String taskRecordNo : taskRecordNos) {
                aiTaskManagerService.updateTestTaskFinish(taskRecordNo, AiTaskDetailEnum.NO_FINISH.getCode());
            }
        }
        return ResultDto.success(null);
    }


}