package cn.caijiajia.collectionchannel.application.service.bpoFile;

import cn.caijiajia.collectionchannel.application.converter.BpoFileConverter;
import cn.caijiajia.collectionchannel.application.service.bpoFile.excel.AbstractBpoExcelFileHandler;
import cn.caijiajia.collectionchannel.domain.bpo.*;
import cn.caijiajia.collectionchannel.dto.constant.file.BpoFileResponseCode;
import cn.caijiajia.collectionchannel.dto.constant.file.BpoFileStatus;
import cn.caijiajia.collectionchannel.dto.constant.file.BpoJobType;
import cn.caijiajia.collectionchannel.dto.req.file.BpoFileCheckReq;
import cn.caijiajia.collectionchannel.dto.req.file.BpoFileListReq;
import cn.caijiajia.collectionchannel.dto.req.file.BpoFileUploadReq;
import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import cn.caijiajia.collectionchannel.dto.resp.file.BpoFileCheckResp;
import cn.caijiajia.collectionchannel.dto.resp.file.BpoFileListResp;
import cn.caijiajia.collectionchannel.dto.resp.file.BpoFileUploadResp;
import cn.caijiajia.collectionchannel.infrastructure.configuration.Configs;
import cn.caijiajia.collectionchannel.infrastructure.constant.RedisConstant;
import cn.caijiajia.collectionchannel.infrastructure.dao.BpoBatchJobStatusDAO;
import cn.caijiajia.collectionchannel.infrastructure.dao.BpoFileUploadLogDAO;
import cn.caijiajia.collectionchannel.infrastructure.dto.BpoUploadConfig;
import cn.caijiajia.collectionchannel.infrastructure.enums.CollectionJobStatusEnum;
import cn.caijiajia.collectionchannel.infrastructure.po.BpoBatchJobStatus;
import cn.caijiajia.collectionchannel.infrastructure.po.BpoFileUploadLog;
import cn.caijiajia.collectionchannel.infrastructure.po.BpoFileUploadLogExample;
import cn.caijiajia.collectionchannel.infrastructure.util.BatchNoUtil;
import cn.caijiajia.collectionchannel.infrastructure.util.DateUtils;
import cn.caijiajia.redis.client.DistributedLock;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.cache.selector.SimpleReadCacheSelector;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * Bpo数据文件
 *
 * @author shijianpeng
 */
@Service
public class BpoFileStrategy implements BpoFile {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private BpoFileUploadLogDAO bpoFileUploadLogDAO;
    @Resource
    private BpoBatchJobStatusDAO bpoBatchJobStatusDAO;
    @Resource
    private List<AbstractBpoExcelFileHandler<?>> abstractExcelFileHandlerList;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private Configs configs;
    @Resource
    private BpoFileConverter bpoFileConverter;

    @Override
    public BpoFileCheckResp checkBpoFile(BpoFileCheckReq req) {
        List<LinkedHashMap<Integer, String>> bpoFileModelList;
        try {
            bpoFileModelList = this.readExcelData(req.getFileContent());
        } catch (Exception e) {
            logger.error("error", e);
            return BpoFileCheckResp.resp(new BpoFileCheckResp(),
                    BpoFileResponseCode.FILE_PARSE_ERROR.getCode(),
                    BpoFileResponseCode.FILE_PARSE_ERROR.getMsg());
        }
        if (CollectionUtils.isEmpty(bpoFileModelList) || bpoFileModelList.size() <= 1) {
            return BpoFileCheckResp.resp(new BpoFileCheckResp(),
                    BpoFileResponseCode.FILE_EMPTY_ERROR.getCode(),
                    BpoFileResponseCode.FILE_EMPTY_ERROR.getMsg());
        }
        List<BpoExcelErrorMsg> bpoExcelErrorMsgList = new CopyOnWriteArrayList<>();
        Map<String, Map<String, String>> bpoExcelMappingConfig = configs.getBpoExcelMappingConfig().get(req.getTenantCode());
        if (bpoExcelMappingConfig == null) {
            return BpoFileCheckResp.resp(new BpoFileCheckResp(),
                    BpoFileResponseCode.EXCEL_FILED_MAP_CONFIG_ERROR.getCode(),
                    BpoFileResponseCode.EXCEL_FILED_MAP_CONFIG_ERROR.getMsg());
        }
        req.getFileType()
                .parallelStream()
                .forEach(fileType -> abstractExcelFileHandlerList.forEach(parser -> {
                    if (parser.isSupport(fileType)) {
                        BpoExcelData<?> bpoExcelData = parser.parseAndCheckExcelData(bpoExcelMappingConfig, bpoFileModelList);
                        if (bpoExcelData != null && CollectionUtils.isNotEmpty(bpoExcelData.getBpoExcelErrorMsgList())) {
                            bpoExcelErrorMsgList.addAll(bpoExcelData.getBpoExcelErrorMsgList());
                        }
                    }
                }));
        if (CollectionUtils.isNotEmpty(bpoExcelErrorMsgList)) {
            BpoFileCheckResp bpoFileCheckResp = BpoFileCheckResp.resp(new BpoFileCheckResp(),
                    BpoFileResponseCode.FILE_CHECK_ERROR.getCode(),
                    BpoFileResponseCode.FILE_CHECK_ERROR.getMsg());
            bpoFileCheckResp.setMessage(this.buildErrorMessage(bpoExcelErrorMsgList));
            return bpoFileCheckResp;
        }
        return BpoFileCheckResp.success(new BpoFileCheckResp());
    }

    @Override
    public BpoFileUploadResp uploadBpoFile(BpoFileUploadReq req) {
        String tenantCode = req.getTenantCode();
        // 加锁
        String key = RedisConstant.BPO_FILE_UPLOAD_LOCK + tenantCode;
        boolean isLock = distributedLock.tryLockV1(key, -1, -1);
        if (!isLock) {
            // 加锁失败
            return BpoFileUploadResp.resp(new BpoFileUploadResp(), BaseResp.ResponseCode.BUSY_OPERATOR);
        }
        BpoFileUploadResp bpoFileUploadResp;
        try {
            bpoFileUploadResp = this.tryUploadBpoFile(req);
        } catch (Exception e) {
            logger.error("error,tenantCode:{}", tenantCode, e);
            bpoFileUploadResp = BpoFileUploadResp.resp(new BpoFileUploadResp(),
                    BaseResp.ResponseCode.SYSTEM_ERROR);
        } finally {
            distributedLock.unlock(key);
        }
        return bpoFileUploadResp;
    }

    @Override
    public BpoFileListResp getBpoFileList(BpoFileListReq req) {
        Integer pageNum = req.getPageNum();
        Integer pageSize = req.getPageSize();
        BpoFileList bpoFileList = bpoFileConverter.as(req);
        bpoFileList.calculateOffset();
        Long count = bpoFileUploadLogDAO.countBpoFileList(bpoFileList);
        BpoFileListResp bpoFileListResp = BpoFileListResp.success(new BpoFileListResp());
        if (count == 0) {
            bpoFileListResp.initEmptyPage();
            return bpoFileListResp;
        }
        List<BpoFileUploadLog> bpoFileUploadLogList = bpoFileUploadLogDAO.selectBpoFileList(bpoFileList);
        bpoFileListResp.setTotal(count);
        bpoFileListResp.setPageNum(pageNum);
        bpoFileListResp.setPageSize(pageSize);
        bpoFileListResp.setData(bpoFileConverter.of(bpoFileUploadLogList));
        return bpoFileListResp;
    }

    /**
     * 尝试上传Bpo文件
     *
     * @param req req
     * @return BpoFileUploadResp
     */
    private BpoFileUploadResp tryUploadBpoFile(BpoFileUploadReq req) {
        String tenantCode = req.getTenantCode();
        String batchNo = BatchNoUtil.getSimpleBatchNo(new Date());
        // 校验
        BpoFileUploadResp bpoFileUploadResp = this.checkBeforeUploadBpoFile(req);
        if (bpoFileUploadResp != null) {
            return bpoFileUploadResp;
        }
        List<LinkedHashMap<Integer, String>> bpoFileModelList;
        try {
            // 读取文件
            bpoFileModelList = this.readExcelData(req.getFileContent());
        } catch (Exception e) {
            logger.error("error", e);
            return BpoFileUploadResp.resp(new BpoFileUploadResp(),
                    BpoFileResponseCode.FILE_PARSE_ERROR.getCode(),
                    BpoFileResponseCode.FILE_PARSE_ERROR.getMsg());
        }
        // 校验文件
        if (CollectionUtils.isEmpty(bpoFileModelList) || bpoFileModelList.size() <= 1) {
            return BpoFileUploadResp.resp(new BpoFileUploadResp(),
                    BpoFileResponseCode.FILE_EMPTY_ERROR.getCode(),
                    BpoFileResponseCode.FILE_EMPTY_ERROR.getMsg());
        }
        // 错误信息
        List<BpoExcelErrorMsg> bpoExcelErrorMsgList = new CopyOnWriteArrayList<>();
        List<BpoExcelData> bpoExcelDataList = new CopyOnWriteArrayList<>();
        // 配置
        Map<String, Map<String, String>> bpoExcelMappingConfig = configs.getBpoExcelMappingConfig().get(tenantCode);
        if (bpoExcelMappingConfig == null) {
            return BpoFileUploadResp.resp(new BpoFileUploadResp(),
                    BpoFileResponseCode.EXCEL_FILED_MAP_CONFIG_ERROR.getCode(),
                    BpoFileResponseCode.EXCEL_FILED_MAP_CONFIG_ERROR.getMsg());
        }
        // by 处理类 解析数据
        req.getFileType()
                .parallelStream()
                .forEach(fileType -> abstractExcelFileHandlerList.forEach(parser -> {
                    // 是否支持
                    if (parser.isSupport(fileType)) {
                        // 检查并解析
                        BpoExcelData<?> bpoExcelData = parser.parseAndCheckExcelData(bpoExcelMappingConfig, bpoFileModelList);
                        if (bpoExcelData != null) {
                            // 添加到结果
                            bpoExcelDataList.add(bpoExcelData);
                            if (CollectionUtils.isNotEmpty(bpoExcelData.getBpoExcelErrorMsgList())) {
                                // 添加错误到结果
                                bpoExcelErrorMsgList.addAll(bpoExcelData.getBpoExcelErrorMsgList());
                            }
                        }
                    }
                }));
        // 是否有错误
        if (CollectionUtils.isNotEmpty(bpoExcelErrorMsgList)) {
            bpoFileUploadResp = BpoFileUploadResp.resp(new BpoFileUploadResp(),
                    BpoFileResponseCode.FILE_CHECK_ERROR.getCode(),
                    BpoFileResponseCode.FILE_CHECK_ERROR.getMsg());
            bpoFileUploadResp.setMessage(this.buildErrorMessage(bpoExcelErrorMsgList));
            return bpoFileUploadResp;
        }
        // 记录log
        this.initRunningUploadLog(tenantCode, batchNo, req);
        // 保存数据
        BpoExcelExtraData bpoExcelExtraData = new BpoExcelExtraData();
        bpoExcelExtraData.setTenantCode(tenantCode);
        bpoExcelExtraData.setBatchNo(batchNo);
        bpoExcelExtraData.setOutDate(req.getOutDate());
        bpoExcelDataList.forEach(bpoExcelData -> {
            String fileType = bpoExcelData.getFileType();
            abstractExcelFileHandlerList.forEach(parser -> {
                if (parser.isSupport(fileType)) {
                    parser.saveData(bpoExcelData, bpoExcelExtraData);
                }
            });
        });
        // 更新log
        this.updateDoneUploadLog(tenantCode, batchNo);
        // 添加任务完成标识
        this.addDoneBpoBatchJobStatus(tenantCode, batchNo);
        return BpoFileUploadResp.success(new BpoFileUploadResp());
    }

    /**
     * 读取Excel文件
     *
     * @param file file
     * @return List<LinkedHashMap < Integer, String>>
     */
    private List<LinkedHashMap<Integer, String>> readExcelData(byte[] file) {
        return EasyExcelFactory.read(new ByteArrayInputStream(file))
                .readCacheSelector(new SimpleReadCacheSelector(configs.getBpoExcelMaxUseMapCacheSize(),
                        configs.getBpoExcelMaxCacheActivateSize()))
                // 跳过1行表头，从第2行读取:
                .headRowNumber(1)
                .sheet(0)
                .doReadSync();
    }

    /**
     * 上传Bpo文件之前，进行校验
     *
     * @param req req
     * @return BpoFileUploadResp
     */
    private BpoFileUploadResp checkBeforeUploadBpoFile(BpoFileUploadReq req) {
        // 出催日期校验
        Date outDate = req.getOutDate();
        if (outDate != null && outDate.before(DateUtils.getTimeAtStartOfDay(new Date()))) {
            return BpoFileUploadResp.resp(new BpoFileUploadResp(),
                    BpoFileResponseCode.OUT_DATE_ERROR.getCode(),
                    BpoFileResponseCode.OUT_DATE_ERROR.getMsg());
        }
        // 上传时间窗校验
        if (this.checkUploadWindow()) {
            return BpoFileUploadResp.resp(new BpoFileUploadResp(),
                    BpoFileResponseCode.UPLOAD_WINDOW_ERROR.getCode(),
                    BpoFileResponseCode.UPLOAD_WINDOW_ERROR.getMsg());
        }
        return null;
    }

    /**
     * 检查是否在BPO离线数据上传解析与入库窗口期
     *
     * @return boolean true 是 false 否
     */
    private boolean checkUploadWindow() {
        BpoUploadConfig bpoUploadConfig = configs.getBpoUploadConfig();
        String uploadStartTime = bpoUploadConfig.getUploadStartTime();
        String uploadEndTime = bpoUploadConfig.getUploadEndTime();
        Date todayTime = new Date();
        String date = DateUtils.formatDate(todayTime, DateUtils.YMD2);
        Date uploadStartDate = DateUtils.getExecuteDate(date.concat(String.valueOf(StrUtil.C_SPACE)).concat(uploadStartTime), DateUtils.YMDHMSS_FORMATTER2);
        Date uploadEndDate = DateUtils.getExecuteDate(date.concat(String.valueOf(StrUtil.C_SPACE)).concat(uploadEndTime), DateUtils.YMDHMSS_FORMATTER2);
        return todayTime.before(uploadStartDate) || todayTime.after(uploadEndDate);
    }

    /**
     * 组装页面所需错误提示
     *
     * @param bpoExcelErrorMsgList 错误信息
     * @return List<String> 错误提示
     */
    private List<String> buildErrorMessage(List<BpoExcelErrorMsg> bpoExcelErrorMsgList) {
        Map<Integer, String> errorMsgMap = bpoExcelErrorMsgList.stream()
                .collect(Collectors.groupingBy(BpoExcelErrorMsg::getIndex, TreeMap::new,
                        Collectors.mapping(BpoExcelErrorMsg::getErrorMsg, Collectors.joining())));
        List<String> message = new ArrayList<>();
        errorMsgMap.forEach((index, errorMsg) -> message.add("第" + (index + 1) + "行，" + errorMsg));
        return message;
    }

    /**
     * 初始化运行中的uploadLog
     *
     * @param tenantCode 租户Code
     * @param batchNo    批次号
     * @param req        req
     */
    private void initRunningUploadLog(String tenantCode, String batchNo, BpoFileUploadReq req) {
        BpoFileUploadLog bpoFileUploadLog = new BpoFileUploadLog();
        bpoFileUploadLog.setTenantCode(tenantCode);
        bpoFileUploadLog.setBatchNo(batchNo);
        bpoFileUploadLog.setFileName(req.getFileName());
        bpoFileUploadLog.setUploadId(UUID.randomUUID().toString());
        bpoFileUploadLog.setStatus(BpoFileStatus.RUNNING.name());
        bpoFileUploadLog.setOperatorName(req.getOperatorName());
        bpoFileUploadLogDAO.insertSelective(bpoFileUploadLog);
        logger.info("insert log running,tenantCode:{},batchNo:{},id:{}", tenantCode, batchNo, bpoFileUploadLog.getId());
    }

    /**
     * 更新uploadLog为Done
     *
     * @param tenantCode 租户code
     * @param batchNo    批次号
     */
    private void updateDoneUploadLog(String tenantCode, String batchNo) {
        BpoFileUploadLog bpoFileUploadLog = new BpoFileUploadLog();
        bpoFileUploadLog.setStatus(BpoFileStatus.DONE.name());
        BpoFileUploadLogExample bpoFileUploadLogExample = new BpoFileUploadLogExample();
        bpoFileUploadLogExample.createCriteria()
                .andTenantCodeEqualTo(tenantCode)
                .andBatchNoEqualTo(batchNo)
                .andStatusEqualTo(BpoFileStatus.RUNNING.name());
        int row = bpoFileUploadLogDAO.updateByExampleSelective(bpoFileUploadLog, bpoFileUploadLogExample);
        logger.info("update upload log done,tenantCode:{},batchNo:{},row:{}", tenantCode, batchNo, row);
    }

    /**
     * 增加BpoJob-Done状态标识
     *
     * @param tenantCode 租户Code
     * @param batchNo    批次号
     */
    private void addDoneBpoBatchJobStatus(String tenantCode, String batchNo) {
        BpoBatchJobStatus bpoBatchJobStatus = new BpoBatchJobStatus();
        bpoBatchJobStatus.setTenantCode(tenantCode);
        bpoBatchJobStatus.setBatchNo(batchNo);
        bpoBatchJobStatus.setJobType(BpoJobType.BPO_UPLOAD.name());
        bpoBatchJobStatus.setStatus(CollectionJobStatusEnum.DONE.name());
        int row = bpoBatchJobStatusDAO.insertSelective(bpoBatchJobStatus);
        logger.info("insert job log done,tenantCode:{},batchNo:{},row:{}", tenantCode, batchNo, row);
    }

}
