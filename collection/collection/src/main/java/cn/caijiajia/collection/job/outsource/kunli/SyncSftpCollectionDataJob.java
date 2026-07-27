package cn.caijiajia.collection.job.outsource.kunli;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.amque.domain.TCollectionTask;
import cn.caijiajia.collection.amque.domain.TCollectionTaskExample;
import cn.caijiajia.collection.amque.domain.TCustomer;
import cn.caijiajia.collection.amque.domain.TCustomerExample;
import cn.caijiajia.collection.amque.mapper.TCollectionTaskMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerMapper;
import cn.caijiajia.collection.bo.outsource.CustomerInfoBo;
import cn.caijiajia.collection.bo.outsourcing.KlCollctionRecordBo;
import cn.caijiajia.collection.bo.sftp.CuijiSftpServer;
import cn.caijiajia.collection.common.constant.CollectionRecordSenderEnum;
import cn.caijiajia.collection.common.constant.CollectionTypeEnum;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.constant.outsourcing.SourceCodeEnum;
import cn.caijiajia.collection.domain.OutsourcedCollectionRecords;
import cn.caijiajia.collection.domain.OutsourcingCollectionRecords;
import cn.caijiajia.collection.dto.CollectionRecordDto;
import cn.caijiajia.collection.dto.CollectionTaskDto;
import cn.caijiajia.collection.mapper.CollectionTaskBatchMapper;
import cn.caijiajia.collection.mapper.OutsourcedCollectionRecordsMapper;
import cn.caijiajia.collection.mapper.OutsourcingCollectionRecordsMapper;
import cn.caijiajia.collection.mapper.ReminderTaskBatchMapper;
import cn.caijiajia.collection.service.executor.KunliCuijiDataFixExecutor;
import cn.caijiajia.collection.util.CommonUtils;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.ParseCsvUtils;
import cn.caijiajia.collection.util.SFTPUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.csvreader.CsvReader;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.primitives.Ints;
import com.jcraft.jsch.SftpException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static cn.caijiajia.collection.common.constant.CollectionConstants.*;


/**
 * 鲲鲤将全量催记数据以".csv"文件传至我司sftp
 * 该job每天同步催记文件的数据至表outsourcing_collection_records并上传至s3进行备份
 */
@Slf4j
@JobInfo(jobName = "syncSftpCollectionDataJob")
public class SyncSftpCollectionDataJob extends JobExecutor {


    @Autowired
    private Configs configs;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private String avayaBucketName;

    @Autowired
    private OutsourcedCollectionRecordsMapper collectionRecordsMapper;

    @Resource
    private TCustomerMapper tCustomerMapper;

    @Resource
    private TCollectionTaskMapper tCollectionTaskMapper;

    @Autowired
    private BatchExecutorService batchExecutorService;

    @Autowired
    private KunliCuijiDataFixExecutor kunliCuijiDataFixExecutor;

    @Override
    public JobResult execute(String externalData) {
        if ("KUNLI_CUIJI_DATA_FIX".equals(externalData)) {
            return kunliCuijiDataFix();
        }
        boolean isSuccessful = syncCollectionRecordFiles(externalData);
        return new JobResult(
                isSuccessful ? JobCodeMessages.SUCCESS_CODE : JobCodeMessages.CANCEL_CODE,
                isSuccessful ? JobCodeMessages.SUCCESS_MESSAGE : JobCodeMessages.CANCEL_MESSAGE
        );
    }


    /**
     * 修复催记记录custNo为空的数据
     */
    private JobResult kunliCuijiDataFix() {
        batchExecutorService.execute(kunliCuijiDataFixExecutor, "");
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 下载sftp催记文件，解析落表
     * sftp file path：/collection/outsources/channel_kunli/yyyyMMdd/xx.csv
     *
     * @param externalData
     * @return
     */
    private boolean syncCollectionRecordFiles(String externalData) {
        String sftpFileName = null;
        int parseCount = 0;
        int errorCount = 0;
        AtomicInteger totalCount = new AtomicInteger(0);
        try {
            // sftp账号配置
            CuijiSftpServer cuijiSftpServer = configs.getCuijiSftpServer();
            Map<String, CuijiSftpServer.SftpAccount> sftpAccountMap = cuijiSftpServer.getSftpAccount();
            CuijiSftpServer.SftpAccount kunLiAccount = sftpAccountMap.get(SourceCodeEnum.KL.getFullName());

            // 催记字段映射配置
            Map<String, Map<String, String>> tableMap = configs.getKunLiCsvParseConfig();
            Map<String, String> csvParseConfig = tableMap.get(SourceCodeEnum.KL.getFullName());

            List<Date> assignDateList = DateUtils.getAssignDates(externalData);
            SimpleDateFormat fileNameSuffixDateFormat = new SimpleDateFormat("yyyyMMdd");
            SimpleDateFormat filePathDateFormat = new SimpleDateFormat("yyyy-MM-dd");
            if (!kunLiAccount.isOpen()) {
                return true;
            }
            for (Date assignDate : assignDateList) {
                String filePathDate = filePathDateFormat.format(assignDate);
                String fileNameSuffixDate = fileNameSuffixDateFormat.format(assignDate);
                String sftpFilePath = kunLiAccount.getPath1() + filePathDate;
                sftpFileName = FILE_PREFIX + fileNameSuffixDate + "0001.csv";

                // 1.从sftp获取文件流并保存在临时文件
                SFTPUtil sftpUtil = new SFTPUtil(kunLiAccount.getUsername(), kunLiAccount.getPassword(), kunLiAccount.getHost(), kunLiAccount.getPort());
                File downloadFile = sftpUtil.downloadFile(sftpFilePath, sftpFileName);
                if (downloadFile == null) {
                    log.warn("syncSftpCollectionDataJob - 文件下载失败; 文件路径：{}; 文件名：{}", sftpFilePath, sftpFileName);
                    continue;
                }

                // 2.上传文件到s3进行备份  (去除文件目录开头的"/")
                String s3Floder = sftpFilePath.startsWith("/") ? sftpFilePath.substring(1) : sftpFilePath;
                s3Service.uploadFile(avayaBucketName, s3Floder, downloadFile);

                // 3.csv 读取文件
                CsvReader csvReader = new CsvReader(downloadFile.getName(), DELIMITER, Charset.forName("UTF-8"));
                csvReader.setSafetySwitch(false);
                csvReader.readHeaders();
                // @winter 这里之所以会重新set第一列的 header key，原因见：https://blog.csdn.net/w605283073/article/details/80630272
                String[] headers = csvReader.getHeaders();
                headers[0] = "service_type";
                csvReader.setHeaders(headers);

                // 4. 解析
                List<OutsourcedCollectionRecords> recordList = Lists.newArrayList();
                List<String> operationIdList = Lists.newArrayList();
                List<String> cusNoList = Lists.newArrayList();
                while (csvReader.readRecord()) {
                    OutsourcedCollectionRecords record = new OutsourcedCollectionRecords();
                    try {
                        ParseCsvUtils.setAllFieldValue(record, csvReader, csvParseConfig);
                    } catch (Exception e) {
                        log.warn("syncSftpCollectionDataJob - 属性转换失败", e);
                        errorCount++;
                        continue;
                    }

                    if (StringUtils.isNotBlank(record.getOperationId()) && !operationIdList.contains(record.getOperationId())) {
                        operationIdList.add(record.getOperationId());
                        recordList.add(record);
                    } else {
                        errorCount++;
//                        log.warn("syncSftpCollectionDataJob - 会话id缺失或重复:{}", record);
                        continue;
                    }

                    if (StringUtils.isNotBlank(record.getCusNo()) && !cusNoList.contains(record.getCusNo())) {
                        cusNoList.add(record.getCusNo());
                    } else {
                        errorCount++;
//                        log.warn("syncSftpCollectionDataJob - 批次号或进件号缺失:{}", record);

                    }

                    if (RECORD_BATCH_SIZE <= recordList.size()) {
                        parseCount += recordList.size();
                        totalCount.addAndGet(this.batchInsertRecord(operationIdList, cusNoList, recordList));
                        operationIdList.clear();
                        cusNoList.clear();
                        recordList.clear();
                    }
                }

                csvReader.close();
                parseCount += recordList.size();
                totalCount.addAndGet(this.batchInsertRecord(operationIdList, cusNoList, recordList));
                operationIdList.clear();
                cusNoList.clear();
                recordList.clear();
                downloadFile.delete();
                CommonUtils.pauseNicely(500);

            }

            log.info("syncSftpCollectionDataJob - 同步成功 - sftp文件名:{}; 解析{}条; 异常{}条; 入库{}条"
                    , sftpFileName, parseCount, errorCount, totalCount.get());

        } catch (Exception e) {
            log.warn("syncSftpCollectionDataJob - 同步失败 - sftp文件名:{}; 解析{}条; 异常{}条; 入库{}条"
                    , sftpFileName, parseCount, errorCount, totalCount.get(), e);
            return false;
        }
        return true;
    }

    /**
     * 批量补全客户号、会话排重、插入记录
     *
     * @param sessionIdList
     * @param cusNoList
     * @param recordList
     * @return
     */
    private int batchInsertRecord(List<String> sessionIdList,
                                  List<String> cusNoList,
                                  List<OutsourcedCollectionRecords> recordList) {

        List<String> existedOperationIds = Lists.newArrayList();
        int successCount = 0;

        // 补全uid
        List<CustomerInfoBo> customerInfoBos = Lists.newArrayList();
        List<List<String>> groupOperationIds = Lists.partition(cusNoList, MYSQL_QUERY_BATCH_LIMIT);
        List<List<String>> groupCusNos = Lists.partition(cusNoList, MYSQL_QUERY_BATCH_LIMIT);

        groupOperationIds.forEach(operationIds -> {
            existedOperationIds.addAll(collectionRecordsMapper.findExistedOperationIds(operationIds, SourceCodeEnum.WOYANG.name()));
        });

        groupCusNos.forEach(cusNos -> {
            customerInfoBos.addAll(tCustomerMapper.queryUidByCusNo(cusNos));
        });

        Map<String, String> customerInfoMap = new HashMap<>(
                customerInfoBos.stream().collect(
                        Collectors.toMap(CustomerInfoBo::getCustomerNo, CustomerInfoBo::getUid, (key1, key2) -> key2)));
        cusNoList.clear();
        sessionIdList.clear();
        groupCusNos.clear();
        groupOperationIds.clear();
        customerInfoBos.clear();

        // 遍历排重、补全客户号
        for (int i = recordList.size() - 1; i >= 0; i--) {
            OutsourcedCollectionRecords record = recordList.get(i);
            if (existedOperationIds.contains(record.getOperationId())) {
                recordList.remove(i);
            } else {
                // 补全客户号
                record.setUid(customerInfoMap.get(record.getCusNo()));
            }

        }

        existedOperationIds.clear();
        if (CollectionUtils.isEmpty(recordList)) {
            log.info("syncSftpCollectionDataJob - 无效数据");
            return 0;
        }

        List<List<OutsourcedCollectionRecords>> parts = Lists.partition(recordList, MYSQL_INSERT_BATCH_LIMIT);
        for (List<OutsourcedCollectionRecords> part : parts) {
            if (CollectionUtils.isEmpty(part)) {
                continue;
            }
            successCount += collectionRecordsMapper.batchInsert(part);
            CommonUtils.pauseNicely(50);
        }

        recordList.clear();
        return successCount;
    }

}
