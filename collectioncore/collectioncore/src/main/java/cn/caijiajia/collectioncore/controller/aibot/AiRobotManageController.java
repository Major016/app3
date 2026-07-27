package cn.caijiajia.collectioncore.controller.aibot;

import cn.caijiajia.collectioncore.common.req.aibot.AiRobotCallTestTemplateReq;
import cn.caijiajia.collectioncore.common.req.deepspeaker.*;
import cn.caijiajia.collectioncore.common.resp.AiCallChatLogResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.*;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.common.vo.AiCallTemplateParamsVo;
import cn.caijiajia.collectioncore.common.vo.AiRobotSimpleVo;
import cn.caijiajia.collectioncore.common.vo.airobot.text.AiRobotChannelVo;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiRobotBaseInfoMapper;
import cn.caijiajia.collectioncore.service.aibot.AiRobotManageCallTestService;
import cn.caijiajia.collectioncore.service.aibot.AiRobotManageExpansionService;
import cn.caijiajia.collectioncore.service.aibot.AiRobotManageService;
import cn.caijiajia.collectioncore.service.aicall.AiCallChatLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 机器人配置管理
 * 文件名：AiRobotManageController
 * 创建日期：2025/10/16
 * 作者：wangtianqi
 */
@RestController
@RequestMapping("/airobot/manage")
@Api(tags = "机器人配置管理")
@Slf4j
public class AiRobotManageController {

    @Autowired
    private AiRobotBaseInfoMapper aiRobotBaseInfoMapper;

    @Autowired
    private AiRobotManageService aiRobotManageService;

    @Autowired
    private AiCallChatLogService aiCallChatLogService;

    @Autowired
    private AiRobotManageExpansionService aiRobotManageExpansionService;

    @Autowired
    private AiRobotManageCallTestService aiRobotManageCallTestService;

    /**
     * 新增机器人配置
     * @param aiRobotManageCreateReq 新增机器人配置请求
     * @return 结果DTO
     */
    @PostMapping("/create")
    @ApiOperation(value = "新增机器人配置")
    public ResultDto<AiRobotSimpleVo> create(@RequestBody AiRobotManageCreateReq aiRobotManageCreateReq) {
        try {
            return aiRobotManageService.createRobot(aiRobotManageCreateReq);
        } catch (Exception e) {
            log.error("新增机器人配置失败:{}", e.getMessage());
            return ResultDto.fail(ResultDto.CODE_FAIL, "新增机器人配置失败 " + e.getMessage());
        }
    }

    /**
     * 更新机器人配置
     * @param aiRobotManageUpdateReq 更新机器人配置请求
     * @return 结果DTO
     */
    @PostMapping("/update")
    @ApiOperation(value = "更新机器人配置")
    public ResultDto<AiRobotSimpleVo> update(@RequestBody AiRobotManageUpdateReq aiRobotManageUpdateReq) {
        try {
            return aiRobotManageService.updateRobot(aiRobotManageUpdateReq);
        } catch (Exception e) {
            log.error("更新机器人配置失败:{}", e.getMessage());
            return ResultDto.fail(ResultDto.CODE_FAIL, "更新机器人配置失败");
        }
    }

    /**
     * 查询机器人列表
     * @param aiRobotManageListReq 查询机器人列表请求
     * @return 机器人列表
     */
    @PostMapping("/list")
    @ApiOperation(value = "查询机器人列表")
    public ResultDto<PageBean<AiRobotManageListResp>> list(@RequestBody AiRobotManageListReq aiRobotManageListReq) {
        return aiRobotManageService.getRobotList(aiRobotManageListReq);
    }

    /**
     * 查询机器人版本列表(分页)
     * @param req 机器人id
     * @return 机器人版本列表
     */
    @PostMapping("/versions")
    @ApiOperation("查询机器人版本列表(分页)")
    public ResultDto<PageBean<AiRobotVersionResp>> queryVersionList(@RequestBody AiRobotVersionListReq req) {
        return aiRobotManageService.queryVersionList(req);
    }

    /**
     * 查询机器人版本列表
     * @param aiRobotId 机器人id
     * @return 机器人全部版本
     */
    @GetMapping("/versions")
    @ApiOperation("查询机器人版本列表")
    public ResultDto<List<AiRobotVersionResp>> queryAllVersionById(@RequestParam("aiRobotId") String aiRobotId) {
        return aiRobotManageService.queryAllVersionById(aiRobotId);
    }

    /**
     * 机器人复制详情
     * @param aiRobotId 机器人id
     * @return 结果DTO
     */
    @GetMapping("/copy/{aiRobotId}")
    @ApiOperation("机器人复制详情")
    public ResultDto<AiRobotManageResps> copyRobot(@PathVariable("aiRobotId") String aiRobotId) {
        return aiRobotManageService.getRobotCopyDetail(aiRobotId);
    }

    /**
     * 机器人版本复制详情（根据版本号获取）
     * @param aiRobotId 机器人id
     * @param version 版本
     * @return 结果DTO
     */
    @GetMapping("/copy/{aiRobotId}/{version}")
    @ApiOperation("机器人版本复制详情")
    public ResultDto<AiRobotManageResps> copyVersion(@PathVariable("aiRobotId") String aiRobotId, @PathVariable("version") Integer version) {
        return aiRobotManageService.getVersionCopyDetail(aiRobotId, version);
    }

    /**
     * 查询机器人详情
     * @param aiRobotId 机器人id
     * @return 结果DTO
     */
    @GetMapping("/info/{aiRobotId}")
    @ApiOperation("根据机器人id获取机器人详情")
    public ResultDto<AiRobotManageResps> info(@PathVariable("aiRobotId") String aiRobotId) {
        return aiRobotManageService.getRobotDetail(aiRobotId);
    }

    /**
     * 查询机器人具体某一个版本的详情
     * @param aiRobotId 机器人id
     * @param version 机器人版本
     * @return 结果DTO
     */
    @GetMapping("/info/{aiRobotId}/{version}")
    @ApiOperation("根据机器人id和版本机器人详情")
    public ResultDto<AiRobotManageVersionInfoResps> info(@PathVariable("aiRobotId") String aiRobotId, @PathVariable("version") Integer version) {
        return aiRobotManageService.versionInfo(aiRobotId, version);
    }

    /**
     * 导出机器人提示词配置
     * @param aiRobotId 机器人id
     * @param version 机器人版本
     * @param response HTTP响应
     */
    @GetMapping("/export/{aiRobotId}/{version}")
    @ApiOperation("导出机器人提示词配置")
    public void exportPromptConfig(@PathVariable("aiRobotId") String aiRobotId, @PathVariable("version") Integer version,
                                   HttpServletResponse response) throws Exception {
        aiRobotManageService.exportPromptConfig(aiRobotId, version, response);
    }

    /**
     * 导入机器人提示词配置
     * @param aiRobotId 机器人id
     * @param version 机器人版本
     * @param file 配置文件
     * @return ResultDto<Void> 结果DTO
     */
    @PostMapping("/import/{aiRobotId}/{version}")
    @ApiOperation("导入机器人提示词配置")
    public ResultDto<Void> importPromptConfig(@PathVariable("aiRobotId") String aiRobotId, @PathVariable("version") Integer version,
                                              @RequestParam("file") MultipartFile file) {
        return aiRobotManageService.importPromptConfig(aiRobotId, version, file);
    }

    /**
     * 机器人测试(陪练)
     * @param aiRobotId 机器人id
     * @param version 机器人版本
     * @return 结果DTO
     */
    @GetMapping("/test/{aiRobotId}/{version}")
    @ApiOperation("机器人测试")
    public ResultDto<Void> test(@PathVariable("aiRobotId") String aiRobotId, @PathVariable("version") Integer version) {
        aiRobotManageService.createTestTask(aiRobotId, version);
        return ResultDto.success( null);
    }

    /**
     * 查询AI机器人测试模板数据（新增）
     * @param req 请求参数（aiTaskRecordNo是 ai_call_record表的biz_serial）
     * @return ResultDto<List<String>> 测试模板展示数据
     */
    @PostMapping("/test/result/template")
    @ApiOperation("测试结果模板数据查询")
    public ResultDto<List<AiRobotTestTemplateResp>> queryAiRobotTestTemplate(@RequestBody @Validated AiRobotCallTestTemplateReq req) {
        try {
            return  aiRobotManageExpansionService.queryAiRobotTestTemplate(req);
        } catch (Exception e) {
            log.error("获取机器人配置模板失败:{}", e.getMessage());
            return ResultDto.fail(ResultDto.CODE_FAIL, "获取机器人配置模板失败 " + e.getMessage());
        }
    }


    /**
     * 机器人测试报告查询（新增）
     * @param aiRobotId 机器人id
     * @param version 机器人版本
     * @return 测试结果
     */
    @GetMapping("/test/result/{aiRobotId}/{version}")
    @ApiOperation("机器人测试报告查询")
    public ResultDto<Object> testResult(@PathVariable("aiRobotId") String aiRobotId, @PathVariable("version") Integer version) {
        return aiRobotManageService.queryTestResult(aiRobotId, version);
    }

    /**
     * 机械人名称列表
     * @param tenant 租户ID(可选)
     * @return 机械人名称列表
     */
    @GetMapping("/nameList")
    @ApiOperation("机械人名称列表")
    public ResultDto<List<String>> nameList(@RequestParam(value = "tenant", required = false) String tenant) {
        return ResultDto.success(aiRobotBaseInfoMapper.selectAllRobotNames(tenant));
    }

    /**
     * 机械人名称+id列表
     * @return 机械人名称列表
     */
    @GetMapping("/robotsList")
    @ApiOperation("机械人id名称列表")
    public ResultDto<List<AiRobotSimpleVo>> robotsList() {
        return ResultDto.success(aiRobotBaseInfoMapper.selectActiveRobot());
    }

    /**
     * 生效中机械人名称+id列表
     * @param aiRobotNameListReq 参数
     * @return 生效中机械人名称列表
     */
    @PostMapping("/activeRobotsList")
    @ApiOperation("机械人id名称列表")
    public ResultDto<List<AiRobotSimpleVo>> activeRobotsList(@RequestBody AiRobotNameListReq aiRobotNameListReq) {
        return ResultDto.success(aiRobotManageService.getActiveRobotListByTenant(aiRobotNameListReq.getTenant(), aiRobotNameListReq.getBusinessTypes(), aiRobotNameListReq.getActive()));
    }

    /**
     * 提交外呼机器人测试报告（新增）
     *
     * @param aiRobotTestResultSubmitReq AI机器人测试结果提交请求参数
     * @return 返回操作结果，成功时返回空的ResultDto对象
     */
    @PostMapping("/test/result/submit")
    @ApiOperation("测试结果提交（呼叫）")
    public ResultDto<Void> testAiRobotCallResultSubmit(@RequestBody AiRobotTestSubmitReq aiRobotTestResultSubmitReq) {
        // 提交测试结果到AI任务聊天服务
        return aiRobotManageExpansionService.submitTestResult(aiRobotTestResultSubmitReq);
    }

    /**
     * 外呼机器人灰度上线申请数据展示（新增）
     *
     * @param req 请求参数
     * @return 返回操作结果，成功时返回空的ResultDto对象
     */
    @PostMapping("/test/get/approval/data")
    @ApiOperation("外呼机器人灰度、版本上线、下线展示数据接口")
    public ResultDto<List<AiRobotApprovalDataResp>> testAiRobotApprovalData(@RequestBody AiRobotCallVersionReq  req) {
        return aiRobotManageExpansionService.versionInfo(req);
    }

    /**
     * 机器人测试通过状态更新
     * @param aiRobotId 机器人id
     * @param version 机器人版本
     * @return 结果DTO
     */
    @GetMapping("/test/pass/{aiRobotId}/{version}/{taskRecordNo}")
    @ApiOperation("机器人测试通过状态更新")
    public ResultDto<Void> testPass(@PathVariable("aiRobotId") String aiRobotId, @PathVariable("version") Integer version,
                                    @PathVariable("taskRecordNo") String taskRecordNo, @RequestParam("description") String description) {
        aiRobotManageService.testPass(aiRobotId, version, taskRecordNo, description);
        return ResultDto.success( null);
    }

    /**
     * 机器人测试不通过状态更新
     * @param aiRobotId 机器人id
     * @return 详情
     */
    @GetMapping("/test/no_pass/{aiRobotId}/{version}/{taskRecordNo}")
    @ApiOperation("机器人测试不通过状态更新")
    public ResultDto<Void> testNoPass(@PathVariable("aiRobotId") String aiRobotId, @PathVariable("version") Integer version,
                                      @PathVariable("taskRecordNo") String taskRecordNo) {
         aiRobotManageService.testNoPass(aiRobotId, version, taskRecordNo);
        return ResultDto.success( null);
    }


    /**
     * 获取机器人详情
     * @param aiRobotId 机器人id
     * @return 详情
     */
    @GetMapping("/info_execute/{aiRobotId}")
    @ApiOperation("任务执行获取机器人详情")
    public ResultDto<AiRobotExecuteInfoResp> queryExecuteRobotInfo(@PathVariable("aiRobotId") String aiRobotId) {
        return aiRobotManageService.queryExecuteRobotInfo(aiRobotId);
    }


    /**
     * 获取测试的机器人版本详情
     * @param aiRobotId 机器人id
     * @param version 机器人版本
     * @return 详情
     */
    @GetMapping("/info_execute_test/{aiRobotId}/{version}")
    @ApiOperation("测试任务执行获取机器人详情")
    public ResultDto<AiRobotExecuteInfoResp> queryTestExecuteRobotInfo(@PathVariable("aiRobotId") String aiRobotId, @PathVariable("version") Integer version) {
        return aiRobotManageService.queryTestExecuteRobotInfo(aiRobotId, version);
    }

    /**
     * 机器人下线接口
     * @param aiRobotId 机器人id
     * @return 结果DTO
     */
    @GetMapping("/offline/{aiRobotId}")
    @ApiOperation("机器人下线")
    public ResultDto<String> offlineRobot(@PathVariable("aiRobotId") String aiRobotId) {
        return aiRobotManageService.offLineRobot(aiRobotId);
    }

    /**
     * 机器人删除接口
     * @param aiRobotId 机器人id
     * @return 结果DTO
     */
    @GetMapping("/delete/{aiRobotId}")
    @ApiOperation("根据机器人id删除")
    public ResultDto<String> deleteRobot(@PathVariable("aiRobotId") String aiRobotId) {
        aiRobotManageService.softDeleteRobot(aiRobotId);
        return ResultDto.success(null);
    }

    /**
     * 机器人删除接口（删除某一个版本）
     * @param aiRobotId 机器人id
     * @param version 机器人版本
     * @return 结果DTO
     */
    @GetMapping("/delete/{aiRobotId}/{version}")
    @ApiOperation("根据机器人id和版本删除")
    public ResultDto<String> deleteRobotVersion(@PathVariable("aiRobotId") String aiRobotId, @PathVariable("version") Integer version) {
        aiRobotManageService.softDeleteRobot(aiRobotId, version);
        return ResultDto.success(null);
    }

    /**
     * 获取机器人列表
     * @return AiRobotInfoResp
     */
    @GetMapping("/list_train")
    @ApiOperation("获取机器人列表")
    public ResultDto<List<AiRobotInfoResp>> queryRobotInfo() {
        return ResultDto.success(aiRobotManageService.queryRobotInfo());
    }

    /**
     * 获取机器人列表 包括下线和已删除
     * @return AiRobotInfoResp
     */
    @PostMapping("/list_all")
    @ApiOperation("获取机器人列表")
    public ResultDto<List<AiRobotInfoResp>> queryRobotInfo(@RequestBody List<String> tenants) {
        return ResultDto.success(aiRobotManageService.queryRobotInfo(tenants));
    }

    /**
     * 机器人权限校验
     * @param aiRobotId 机器人id
     * @return 是否有权限
     */
    @GetMapping("/auth/check")
    @ApiOperation("机器人权限校验")
    public ResultDto<Boolean> checkAuth(@RequestParam("aiRobotId") String aiRobotId) {
        return ResultDto.success(aiRobotManageService.checkAuth(aiRobotId));
    }

    /**
     * 任务执行批量获取机器人详情
     * @param aiRobotIds 机器人ids
     * @return 详情
     */
    @PostMapping("/info_execute/batch")
    @ApiOperation("任务执行批量获取机器人详情")
    public ResultDto<List<AiRobotExecuteInfoResp>> batchQueryExecuteRobotInfo(@RequestBody List<String> aiRobotIds) {
        return ResultDto.success(aiRobotManageService.queryExecuteRobotInfoList(aiRobotIds));
    }

    /**
     * 获取测试的机器人版本详情
     * @param aiRobots 机器人id 和版本
     * @return 详情
     */
    @PostMapping("/info_execute_test/batch")
    @ApiOperation("测试任务执行批量获取机器人详情")
    public ResultDto<List<AiRobotExecuteInfoResp>> batchQueryTestExecuteRobotInfo(@RequestBody List<AiRobotVersionQueryReq> aiRobots) {
        // 将请求对象转换为 Pair
        List<Pair<String, Integer>> pairs = new java.util.ArrayList<>();
        if (aiRobots != null) {
            for (AiRobotVersionQueryReq req : aiRobots) {
                if (req != null && req.getAiRobotId() != null && req.getVersion() != null) {
                    pairs.add(Pair.of(req.getAiRobotId(), req.getVersion()));
                }
            }
        }
        return aiRobotManageService.batchQueryTestExecuteRobotInfo(pairs);
    }

    /**
     * 测试页面更新参数（新增）
     * @param aiRobotTestUpdateReq 更新机器人测试页面参数
     * @return 结果DTO
     */
    @PostMapping("/test/update")
    @ApiOperation(value = "更新机器人配置")
    public ResultDto<AiRobotSimpleVo> updateTest(@RequestBody AiRobotTestUpdateReq aiRobotTestUpdateReq) {
        try {
            return aiRobotManageExpansionService.updateTest(aiRobotTestUpdateReq);
        } catch (Exception e) {
            log.error("更新机器人测试配置失败:{}", e.getMessage());
            return ResultDto.fail(ResultDto.CODE_FAIL, "更新机器人测试配置失败");
        }
    }

    /**
     * 获取用户信息变量（新增）
     * @return 结果DTO
     */
    @GetMapping("/query/user/template/params")
    @ApiOperation(value = "获取用户信息变量")
    public ResultDto<List<AiCallTemplateParamsVo>> queryUserTemplatePara() {
        try {
            return aiRobotManageExpansionService.queryUserTemplatePara();
        } catch (Exception e) {
            log.error("获取用户信息变量配置失败:{}", e.getMessage());
            return ResultDto.fail(ResultDto.CODE_FAIL, "获取用户信息变量配置失败");
        }
    }

    /**
     * 外呼机器人测试发起接口（新增）
     * @param aiRobotCallTestReq 外呼请求参数
     * @return 结果DTO 返回taskRecordNo(biz_serial)
     */
    @PostMapping("/test/call/start")
    @ApiOperation(value = "外呼机器人测试")
    public ResultDto<AiRobotCallStartResp> testCall(@RequestBody AiRobotCallTestReq aiRobotCallTestReq) {
        try {
            return aiRobotManageCallTestService.testCall(aiRobotCallTestReq);
        } catch (Exception e) {
            log.error("外呼机器人测试发起失败:{}", e.getMessage());
            return ResultDto.fail(ResultDto.CODE_FAIL, "外呼机器人测试发起失败");
        }
    }

    /**
     * 测试页面获取对话内容（新增）
     * @param aiRobotCallTestTextReq 查询测试对话文本请求参数
     * @return 结果DTO
     */
    @PostMapping("/test/call/text")
    @ApiOperation(value = "外呼机器人测试对话文本查询")
    public ResultDto<List<AiCallChatLogResp>> testCallText(@RequestBody AiRobotCallTestTextReq aiRobotCallTestTextReq) {
        try {
            return ResultDto.success(aiCallChatLogService.getChatLogByVersionId(aiRobotCallTestTextReq));
        } catch (Exception e) {
            log.error("外呼机器人测试对话文本查询失败:{}", e.getMessage());
            return ResultDto.fail(ResultDto.CODE_FAIL, "测试对话文本查询异常");
        }
    }

    /**
     * 校验当前机器人版本是否进行了呼叫（新增）
     * @param aiRobotId 机器人id
     * @param version 机器人版本
     * @return 测试结果
     */
    @GetMapping("/test/call/{aiRobotId}/{version}")
    @ApiOperation("校验当前机器人版本是否进行了呼叫测试")
    public ResultDto<String> testCall(@PathVariable("aiRobotId") String aiRobotId, @PathVariable("version") Integer version) {
        // 版本更新时间小于测试呼叫创建时间 判断是否进行过测试
        try {
            return aiRobotManageExpansionService.testRecord(aiRobotId, version);
        } catch (Exception e) {
            log.error("外呼机器人测试校验失败:{}", e.getMessage());
            return ResultDto.fail(ResultDto.CODE_FAIL, "检验是否外呼异常");
        }
    }

    /**
     * 外呼机器人灰度（新增）
     *
     * @param aiRobotCallGrayReq AI机器人测试结果提交请求参数
     * @return 返回操作结果，成功时返回空的ResultDto对象
     */
    @PostMapping("/gray")
    @ApiOperation("外呼机器人灰度比例调整")
    public ResultDto<Void> aiRobotCallGray(@RequestBody AiRobotGrayReleaseReq aiRobotCallGrayReq) {
        return aiRobotManageExpansionService.aiRobotCallGray(aiRobotCallGrayReq);
    }

    /**
     * 外呼机器人上线（新增）
     * @param aiRobotId 机器人id
     * @param version 机器人版本
     * @return 返回操作结果，成功时返回空的ResultDto对象
     */
    @PostMapping("/online/version/{aiRobotId}/{version}")
    @ApiOperation("外呼机器人版本上线")
    public ResultDto<Void> aiRobotCallVersionOnline(@PathVariable("aiRobotId") String aiRobotId, @PathVariable("version") Integer version) {
        return aiRobotManageExpansionService.aiRobotCallVersionOnline(aiRobotId, version);
    }

    /**
     * 外呼机器人版本下线（新增）
     * @param req 版本下线请求参数
     * @return 返回操作结果，成功时返回空的ResultDto对象
     */
    @PostMapping("/offline/version")
    @ApiOperation("外呼机器人版本下线")
    public ResultDto<Void> aiRobotCallVersionOffline(@RequestBody AiRobotCallOfflineReq req) {
        return  aiRobotManageExpansionService.aiRobotCallVersionOffline(req);
    }

    /**
     * 查询AI机器人测试模板数据（新增）
     * @param req 请求参数（aiTaskRecordNo是 ai_call_record表的biz_serial）
     * @return ResultDto<List<String>> 测试模板展示数据
     */
    @PostMapping("/test/report")
    @ApiOperation("获取测试报告")
    public ResultDto<List<AiRobotTestTemplateResp>> queryAiRobotTestReport(@RequestBody @Validated AiRobotCallTestTemplateReq req) {
        try {
            return  aiRobotManageExpansionService.queryAiRobotTestReport(req);
        } catch (Exception e) {
            log.error("获取测试报告失败:{}", e.getMessage());
            return ResultDto.fail(ResultDto.CODE_FAIL, "测试结果不存在");
        }
    }

    /**
     * 外呼机器人版本下线（新增）
     * @param req 版本下线请求参数
     * @return 返回操作结果，成功时返回空的ResultDto对象
     */
    @PostMapping("/test/status/update")
    @ApiOperation("外呼机器人版本状态变更")
    public ResultDto<Void> aiRobotCallVersionChangeStatus(@RequestBody @Validated AiRobotCallStatusChangeReq req) {
        try {
            return  aiRobotManageExpansionService.aiRobotCallVersionChangeStatus(req);
        } catch (Exception e) {
            log.error("状态变更失败:{}", e.getMessage());
            return ResultDto.fail(ResultDto.CODE_FAIL, "状态变更失败");
        }

    }

    /**
     * 获取AI机器人渠道
     *
     * @return {@link ResultDto }<{@link List }<{@link AiRobotChannelVo }>>
     */
    @GetMapping("/channels")
    @ApiOperation("获得机器人渠道配置")
    public ResultDto<List<AiRobotChannelVo>> getAiRobotChannels() {
        return ResultDto.success(aiRobotManageService.getChannelList());
    }

    /**
     * 查询所有机器人基础信息
     *
     * @param req 查询请求体，支持按租户过滤，可选查询所有可用版本详情
     * @return 机器人基础信息列表
     */
    @PostMapping("/basicInfo/list")
    @ApiOperation("查询所有机器人基础信息")
    public ResultDto<List<AiRobotBasicInfoResp>> queryBasicInfoList(@RequestBody AiRobotBasicInfoQueryReq req) {
        return ResultDto.success(aiRobotManageService.getAllRobotBasicInfo(req));
    }
}