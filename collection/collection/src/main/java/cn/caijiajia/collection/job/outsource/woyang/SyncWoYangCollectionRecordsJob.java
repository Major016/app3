package cn.caijiajia.collection.job.outsource.woyang;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.collection.amque.mapper.TCustomerMapper;
import cn.caijiajia.collection.bo.outsource.CustomerInfoBo;
import cn.caijiajia.collection.bo.sftp.CuijiSftpServer;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.constant.outsourcing.SourceCodeEnum;
import cn.caijiajia.collection.domain.OutsourcedCollectionRecords;
import cn.caijiajia.collection.mapper.OutsourcedCollectionRecordsMapper;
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
import com.google.common.collect.Lists;
import com.jcraft.jsch.SftpException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static cn.caijiajia.collection.common.constant.CollectionConstants.*;

/**
 * 沃泱将全量催记数据以".csv"文件传至我司sftp
 * 该job每天同步催记文件的数据至表outsourced_collection_records并上传至s3进行备份
 */
@Slf4j
@JobInfo(jobName = "syncWoYangCollectionRecordsJob")
public class SyncWoYangCollectionRecordsJob extends JobExecutor {

    @Autowired
    private Configs configs;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private String avayaBucketName;

    @Autowired
    private TCustomerMapper tCustomerMapper;

    @Autowired
    private OutsourcedCollectionRecordsMapper collectionRecordsMapper;

    @Override
    public JobResult execute(String externalData) {
        boolean isSuccessful = syncCollectionRecordFiles(externalData);
        return new JobResult(
                isSuccessful ? JobCodeMessages.SUCCESS_CODE : JobCodeMessages.CANCEL_CODE,
                isSuccessful ? JobCodeMessages.SUCCESS_MESSAGE : JobCodeMessages.CANCEL_MESSAGE
        );
    }

    /**
     * 下载sftp催记文件，解析落表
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
            CuijiSftpServer.SftpAccount sftpAccount = sftpAccountMap.get(SourceCodeEnum.WOYANG.getFullName());

            // 催记字段映射配置
            Map<String, Map<String, String>> tableMap = configs.getKunLiCsvParseConfig();
            Map<String, String> csvParseConfig = tableMap.get(SourceCodeEnum.WOYANG.getFullName());

            List<Date> assignDateList = DateUtils.getAssignDates(externalData);
            SimpleDateFormat filePathDateFormat = new SimpleDateFormat("yyyyMMdd");
            if (!sftpAccount.isOpen()) {
                return true;
            }
            SFTPUtil sftpUtil = new SFTPUtil(sftpAccount.getUsername(), sftpAccount.getPassword(), sftpAccount.getHost(), sftpAccount.getPort());
            sftpUtil.login();

            for (Date assignDate : assignDateList) {
                String filePathDate = filePathDateFormat.format(assignDate);
                String sftpFilePath = sftpAccount.getPath1() + filePathDate;
                sftpFileName = FILE_PREFIX + filePathDate + ".csv";

                // 1.从sftp获取文件流并保存在临时文件
                File downloadFile = sftpUtil.downloadFileWithoutLogin(sftpFilePath, sftpFileName);
                if (downloadFile == null) {
                    log.warn("syncWoYangCollectionRecordsJob - 文件下载失败; 文件路径：{}; 文件名：{}", sftpFilePath, sftpFileName);
                    continue;
                }

                // 2.上传文件到s3进行备份  (去除文件目录开头的"/")
                String s3Floder = sftpFilePath.startsWith("/") ? sftpFilePath.substring(1) : sftpFilePath;
                s3Service.uploadFile(avayaBucketName, s3Floder, downloadFile);

                // 3.csv 读取文件
                CsvReader csvReader = new CsvReader(downloadFile.getName(), DELIMITER, Charset.forName("UTF-8"));
                csvReader.readHeaders();
                // 这里之所以会重新set第一列的 header key，原因见：https://blog.csdn.net/w605283073/article/details/80630272
                String[] headers = csvReader.getHeaders();
                headers[0] = "service_type";
                csvReader.setHeaders(headers);

                // 4. 解析
                List<OutsourcedCollectionRecords> recordList = Lists.newArrayList();
                List<String> operationIdList = Lists.newArrayList();
                List<String> cusNoList = Lists.newArrayList();
                while (csvReader.readRecord()) {
                    parseCount ++;
                    OutsourcedCollectionRecords record = new OutsourcedCollectionRecords();
                    try {
                        ParseCsvUtils.setAllFieldValue(record, csvReader, csvParseConfig);
                    } catch (Exception e) {
                        log.warn("syncWoYangCollectionRecordsJob - 属性转换失败", e);
                        errorCount ++;
                        continue;
                    }

                    if (StringUtils.isNotBlank(record.getOperationId()) && !operationIdList.contains(record.getOperationId())) {
                        operationIdList.add(record.getOperationId());
                        recordList.add(record);
                    } else {
                        errorCount ++;
                        log.warn("syncWoYangCollectionRecordsJob - 唯一标识缺失或重复:{}", record);
                        continue;
                    }

                    if (StringUtils.isNotBlank(record.getCusNo()) && !cusNoList.contains(record.getCusNo())) {
                        cusNoList.add(record.getCusNo());
                    }

                    if (RECORD_BATCH_SIZE <= recordList.size()) {
                        totalCount.addAndGet(this.batchInsertRecord(operationIdList, cusNoList, sftpUtil, sftpFilePath, recordList));
                        operationIdList.clear();
                        cusNoList.clear();
                        recordList.clear();
                    }
                }

                csvReader.close();
                totalCount.addAndGet(this.batchInsertRecord(operationIdList, cusNoList, sftpUtil, sftpFilePath, recordList));
                operationIdList.clear();
                cusNoList.clear();
                recordList.clear();
                downloadFile.delete();
                CommonUtils.pauseNicely(500);

            }

            sftpUtil.logout();
            log.info("syncWoYangCollectionRecordsJob - 同步成功 - sftp文件名:{}; 解析{}条; 异常{}条; 入库{}条"
                    , sftpFileName, parseCount, errorCount, totalCount.get());

        } catch (Exception e) {
            log.warn("syncWoYangCollectionRecordsJob - 同步失败 - sftp文件名:{}; 解析{}条; 异常{}条; 入库{}条"
                    , sftpFileName, parseCount, errorCount, totalCount.get(), e);
            return false;
        }
        return true;
    }

    /**
     * 批量补全uid、记录排重、插入记录、录音文件同步oss
     * @param operationIdList
     * @param cusNoList
     * @param recordList
     * @return
     */
    private int batchInsertRecord(
            List<String> operationIdList,
            List<String> cusNoList,
            SFTPUtil sftpUtil,
            String sftpPath,
            List<OutsourcedCollectionRecords> recordList) {

        List<String> existedOperationIds = Lists.newArrayList();
        int successCount = 0;

        // 补全uid
        List<CustomerInfoBo> customerInfoBos = Lists.newArrayList();
        List<List<String>> groupOperationIds = Lists.partition(operationIdList, MYSQL_QUERY_BATCH_LIMIT);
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
        operationIdList.clear();
        groupCusNos.clear();
        groupOperationIds.clear();
        customerInfoBos.clear();

        // 遍历排重、补全客户号、同步录音文件
        for (int i = recordList.size() - 1; i >= 0; i--) {
            OutsourcedCollectionRecords record = recordList.get(i);
            if (existedOperationIds.contains(record.getOperationId())) {
                recordList.remove(i);
            } else {
                // 补全客户号
                record.setUid(customerInfoMap.get(record.getCusNo()));
                // 同步录音文件
                if (StringUtils.isNotBlank(record.getRecordSftpUrl()) && StringUtils.isNotBlank(record.getCollectionContent())) {
                    String absoluteFilePath = sftpPath + "/" + record.getRecordSftpUrl();
                    InputStream fileStream;
                    try {
                        fileStream = sftpUtil.downloadForIs(absoluteFilePath);
                        if (fileStream != null) {
                            String ossPath = absoluteFilePath.startsWith("/") ? absoluteFilePath.substring(1) : absoluteFilePath;
                            s3Service.uploadFile(avayaBucketName, ossPath, fileStream, "wav");
                            record.setRecordOssUrl(ossPath);
                            fileStream.close();
                        }
                    } catch (SftpException | IOException e) {
                        log.warn("syncWoYangCollectionRecordsJob - 录音下载或者上传至oss发生异常，{}, {}", JSON.toJSONString(record), e);
                    }
                }

            }

        }

        existedOperationIds.clear();
        if (CollectionUtils.isEmpty(recordList)) {
            log.info("syncWoYangCollectionRecordsJob - 无效数据");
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
