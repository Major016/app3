package cn.fintecher.fplms.service.web;


import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.collectionbase.req.JobExecReq;
import cn.caijiajia.collectionbase.req.JobExecStatusReq;
import cn.caijiajia.collectionbase.resp.JobExecStatusResp;
import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.req.BatchJobStatusAddReq;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.OperatorType;
import cn.fintecher.fplms.common.enums.TaskStatus;
import cn.fintecher.fplms.common.model.request.BatchJobChildUpdateReq;
import cn.fintecher.fplms.common.model.request.BatchJobUpdateReq;
import cn.fintecher.fplms.entity.domain.BatchJobStatus;
import cn.fintecher.fplms.entity.domain.BatchJobStatusLog;
import cn.fintecher.fplms.entity.domain.ManualDayJobLog;
import cn.fintecher.fplms.service.constant.DayBatchImportConstant;
import cn.fintecher.fplms.service.model.request.ManualDayBatchJobRequest;
import cn.fintecher.fplms.service.repository.BatchJobStatusLogRepository;
import cn.fintecher.fplms.service.repository.BatchJobStatusRepository;
import cn.fintecher.fplms.service.repository.ManualDayJobRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.repository.mt.BatchJobStatusChildRepository;
import cn.fintecher.fplms.service.repository.mt.MtBatchJobStatusRepository;
import cn.fintecher.fplms.service.service.ManualDayBatchJobService;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@RestController
@RequestMapping("/api/manualDayBatch")
@Api(value = "日批导入手动调用")
public class ManualDayBatchJobController {
    private static final Logger logger = LoggerFactory.getLogger(ManualDayBatchJobController.class);
    @Autowired
    UserRepository userRepository;
    @Autowired
    BatchJobStatusChildRepository batchJobStatusChildRepository;
    @Autowired
    BatchJobStatusRepository batchJobStatusRepository;
    @Autowired
    MtBatchJobStatusRepository mtBatchJobStatusRepository;
    @Autowired
    ManualDayJobRepository manualDayJobRepository;
    @Autowired
    BatchJobStatusLogRepository batchJobStatusLogRepository;
    @Autowired
    private RedisTemplate<String,Object> jacksonObjectRedisTemplate;
    @Resource
    private ManualDayBatchJobService manualDayBatchJobService;
    @Autowired
    private CollectionengineFeignClient collectionengineFeignClient;

    @ApiOperation(value = "检查跑批状态", notes = "检查跑批状态")
    @PostMapping(value = "/checkjobStatus")
    public ResponseEntity<Long> checkjobStatus() {
        Long runingStatus = batchJobStatusRepository.findRuningStatus(DayBatchImportConstant.RUN_ING);
        if(runingStatus ==null||runingStatus ==0){
            logger.info("检查当前无正在跑批的任务");
        }else{
            throw new CjjClientException(ErrorResponseConstant.JOB_STATUS_ERROR_CODE,
                    ErrorResponseConstant.JOB_STATUS_ERROR_MSG);
        }
        return ResponseEntity.ok(runingStatus);
    }

    /**
     * 更新CE跑批状态
     *
     * @param req req
     * @return CommonResult<?>
     */
    @ApiOperation(value = "更新CE跑批状态", notes = "更新CE跑批状态")
    @PostMapping(value = "/updateCeJobStatus")
    public CommonResult<?> updateCeJobStatus(@Valid @RequestBody BatchJobStatusAddReq req) {
        collectionengineFeignClient.updateBatchJobStatus(req);
        return CommonResultUtil.success();
    }

    /**
     * 更新Ares父级跑批状态
     *
     * @param req req
     * @return CommonResult<Integer>
     */
    @ApiOperation(value = "更新Ares父级跑批状态", notes = "更新Ares父级跑批状态")
    @PostMapping(value = "/updateAresJobStatus")
    public CommonResult<Integer> updateAresJobStatus(@Valid @RequestBody BatchJobUpdateReq req) {
        return CommonResultUtil.success(manualDayBatchJobService.updateAresJobStatus(req));
    }

    /**
     * 更新Ares子级跑批Job类型
     *
     * @param req req
     * @return CommonResult<Integer>
     */
    @ApiOperation(value = "更新Ares子级跑批Job类型", notes = "更新Ares子级跑批Job类型")
    @PostMapping(value = "/updateAresJobChildType")
    public CommonResult<Integer> updateAresJobChildType(@Valid @RequestBody BatchJobChildUpdateReq req) {
        return CommonResultUtil.success(manualDayBatchJobService.updateAresJobChildType(req));
    }

    @ApiOperation(value = "查询日批监控记录", notes = "查询日批监控记录")
    @PostMapping(value = "/findManualLog")
    public ResponseEntity<Iterable<ManualDayJobLog> > findManualLog(@RequestBody ManualDayBatchJobRequest request, Pageable pageable) {
        BooleanBuilder booleanBuilder = request.generateQueryBuilder();
        Integer page  =request.getPage();
        Integer size  =request.getSize();
        Sort.Order order = new Sort.Order(Sort.Direction.DESC, "operatorTime").nullsLast();
        pageable = PageRequest.of(page, size, Sort.by(order));
        Page<ManualDayJobLog> all = manualDayJobRepository.findAll(booleanBuilder, pageable);
        return ResponseEntity.ok().body(all);
    }

    @ApiOperation(value = "开始日批手动处理", notes = "开始日批手动处理")
    @PostMapping(value = "/startManualJob")
    public ResponseEntity<List<BatchJobStatusLog>> startManualJob( HttpServletRequest request) {
        String batchNo = (String) batchJobStatusRepository.findMaxBatchNo();
        List<BatchJobStatus> byBatchNo = batchJobStatusRepository.findByBatchNo(batchNo);
        String accessToken = request.getHeader("X-UserToken");
        String userId = (String) jacksonObjectRedisTemplate.opsForValue().get("user:id:" + accessToken);
        String userName = userRepository.findUserNameById(userId);
        try {
            batchJobStatusRepository.deleteAll(byBatchNo);
            batchJobStatusChildRepository.deleteByBatchNo(batchNo);
            mtBatchJobStatusRepository.updateDone(batchNo);
        } catch (Exception e){
            logger.error("手动处理失败");
            saveLog(userName,TaskStatus.FAILURE);
            return ResponseEntity.ok().body(null);
        }
        ArrayList<BatchJobStatusLog> batchJobStatuses = new ArrayList<>();
        byBatchNo.forEach(batchJobStatus -> {
            BatchJobStatusLog batchJobStatusLog = new BatchJobStatusLog();
            BeanUtils.copyProperties(batchJobStatus,batchJobStatusLog);
            batchJobStatuses.add(batchJobStatusLog);
        });
        batchJobStatusLogRepository.saveAll(batchJobStatuses);
        saveLog(userName,TaskStatus.SUCCESS);
        return ResponseEntity.ok().body(batchJobStatuses);
    }
    private void saveLog(String userName,TaskStatus taskStatus){
        ManualDayJobLog manualDayJobLog = new ManualDayJobLog();
        Date date = new Date();
        manualDayJobLog.setOperatorTime(date);
        manualDayJobLog.setCreatedAt(date);
        manualDayJobLog.setUpdatedAt(date);
        manualDayJobLog.setOperatorType(OperatorType.MT_TABLE_IMPORT);
        manualDayJobLog.setJobLog("中间表数据同步操作成功");
        manualDayJobLog.setOperatorRealName(userName);
        manualDayJobLog.setJobStatus(taskStatus);
        manualDayJobRepository.saveAndFlush(manualDayJobLog);
    }

    /**
     * 执行Job
     *
     * @param req req
     * @return JobExecResp
     */
    @ApiOperation(value = "执行Job", notes = "执行Job")
    @PostMapping("/job/exec")
    public CommonResult<?> execJob(@RequestBody @Valid JobExecReq req) {
        manualDayBatchJobService.execJob(req);
        return CommonResultUtil.success();
    }

    /**
     * 获取Job执行结果
     *
     * @param req req
     * @return JobExecStatusResp
     */
    @ApiOperation(value = "获取Job执行结果", notes = "获取Job执行结果")
    @GetMapping("/job/status")
    public CommonResult<JobExecStatusResp> getJobExecuteStatus(@Valid JobExecStatusReq req) {
        return CommonResultUtil.success(manualDayBatchJobService.getJobExecuteStatus(req));
    }
}
