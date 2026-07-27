package cn.caijiajia.collection.service;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.collection.aifinfo.domain.PlcAifBlackProductionV2;
import cn.caijiajia.collection.aifinfo.domain.PlcAifBlackProductionV2Example;
import cn.caijiajia.collection.aifinfo.mapper.PlcAifBlackProductionV2Mapper;
import cn.caijiajia.collection.ares.domain.PlcCommonJobStatus;
import cn.caijiajia.collection.ares.domain.PlcCommonJobStatusExample;
import cn.caijiajia.collection.ares.mapper.PlcCommonJobStatusMapper;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.constant.JobStatus;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.rsa.SplitIndexUtil;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Holder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * The type Aif dp v 2 service.
 */
@Component
@Slf4j
public class AifDpV2Service {
    /**
     * The Plc common job status mapper.
     */
    @Autowired
    PlcCommonJobStatusMapper plcCommonJobStatusMapper;
    /**
     * The Configs.
     */
    @Autowired
    Configs configs;
    @Autowired
    private OssService ossService;

    @Value("${dp.collection.oss.bucketName}")
    private String dpBucketName;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private PlcAifBlackProductionV2Mapper plcAifBlackProductionV2Mapper;

    /**
     * Aif oss send.
     *
     * @param ds the ds
     */
    public void aifOssSend(String ds){

        if(StringUtils.isEmpty(ds)){
            ds = DateUtil.format(DateUtil.offsetDay(DateUtil.date().toJdkDate(),-1) ,DateUtils.YMD);
        }
        Holder<String> holder = new Holder<>(ds);

        distributedLock.tryLock(CollectionConstants.AIF_DATA_JOB_KEY);
        try{
            PlcCommonJobStatusExample example = new PlcCommonJobStatusExample();
            example.createCriteria().andBusinessNoEqualTo(holder.get()).andJobNameEqualTo(CollectionConstants.AIF_DATA_V2_JOB);
            List<PlcCommonJobStatus> plcCommonJobStatuses = plcCommonJobStatusMapper.selectByExample(example);
            if(!CollectionUtils.isEmpty(plcCommonJobStatuses)){
                if(JobStatus.FAIL.name().equals(plcCommonJobStatuses.get(0).getStatus())){
                    PlcCommonJobStatus plcCommonJobStatus = plcCommonJobStatuses.get(0);
                    plcCommonJobStatus.setStatus(JobStatus.RUNNING.name());
                    plcCommonJobStatus.setUpdatedAt(new Date());
                    plcCommonJobStatusMapper.updateByPrimaryKey(plcCommonJobStatus);
                    PlcAifBlackProductionV2Example example1 = new PlcAifBlackProductionV2Example();
                    example1.createCriteria().andBatchNoEqualTo(holder.get());
                    plcAifBlackProductionV2Mapper.deleteByExample(example1);
                }else{
                    log.warn("aifOssSend跳过:{}",holder.get());
                    return;
                }
            }else{
                PlcCommonJobStatus record = new PlcCommonJobStatus();
                record.setBusinessNo(holder.get());
                record.setJobName(CollectionConstants.AIF_DATA_V2_JOB);
                record.setCompleteTime(new Date());
                record.setCreatedAt(new Date());
                record.setUpdatedAt(new Date());
                record.setStatus(JobStatus.RUNNING.name());
                plcCommonJobStatusMapper.insert(record);
            }

            //获取oss文件
            String aifDataPath = configs.getAifDataFilePath()+"/"+CollectionConstants.AIF_DATA_DP_V2_TABLE+"/ds="+holder.get();
            List<String> aifDataAddress = getOssDPFileAllPath(aifDataPath);
            if(CollectionUtils.isEmpty(aifDataAddress)){
                throw new CjjClientException(1,"文件不存在");
            }

            List<String> aifDataInfo = getOssDPFileInfo(aifDataAddress);

            List<PlcAifBlackProductionV2> aifBlackProductions = new ArrayList<>();
            aifDataInfo.stream().forEach(msg->{
                log.info(msg);
                String[] tempInfo = msg.split(",");
                PlcAifBlackProductionV2 aifBlackProduction = new PlcAifBlackProductionV2();
                aifBlackProduction.setBatchNo(holder.get());
                aifBlackProduction.setIdNo(tempInfo[0]);
                aifBlackProduction.setIdNoType1(tempInfo[1]);
                aifBlackProduction.setIdNoType2(tempInfo[2]);
                aifBlackProduction.setCivilSubjectType(tempInfo[3]);
                aifBlackProduction.setIsCustomer(tempInfo[4]);
                aifBlackProduction.setIdentifyType1(tempInfo[5]);
                aifBlackProduction.setIdentifyType2(tempInfo[6]);
                aifBlackProduction.setIdentifyType1Label(tempInfo[7]);
                aifBlackProduction.setLabelEncoded(tempInfo[8]);
                aifBlackProductions.add(aifBlackProduction);
            });
            List<List<PlcAifBlackProductionV2>> lists = SplitIndexUtil.groupListByQuantity(aifBlackProductions, 1000);

            lists.stream().forEach(productions -> {
                plcAifBlackProductionV2Mapper.batchSaveInfo(productions);
            });

            updateJobStatus(ds,CollectionConstants.AIF_DATA_V2_JOB,JobStatus.SUCCESS.name(),Long.valueOf(aifDataInfo.size()+""));

        }catch (Exception e){
            log.error("aif数据库入库异常",e);
            updateJobStatus(holder.get(),CollectionConstants.AIF_DATA_V2_JOB,JobStatus.FAIL.name(), 0L);
            throw new CjjClientException(1,"aif数据库入库异常");
        }finally{
            distributedLock.unlock(CollectionConstants.AIF_DATA_JOB_KEY);
        }
    }


    /**
     * Get oss dp file all path list.
     *
     * @param filePath the file path
     * @return the list
     */
    public List<String> getOssDPFileAllPath(String filePath){
        List<String> files = new ArrayList<>();
        AliyunVaultContext.setAccount("bigdata");
        try{
            ObjectListing objectListing = ossService.listObjects(dpBucketName,filePath);
            objectListing.getObjectSummaries().stream().forEach(ossObjectSummary -> {
                files.add(ossObjectSummary.getKey());
            });
        }finally {
            AliyunVaultContext.removeAccount();
        }
        return files;
    }


    /**
     * Update job status.
     *
     * @param batchNo the batch no
     * @param jobType the job type
     * @param status  the status
     * @param num     the num
     */
    public void updateJobStatus(String batchNo,String jobType,String status,Long num){
        PlcCommonJobStatus record = new PlcCommonJobStatus();
        record.setStatus(status);
        record.setCompleteCount(num);
        record.setCompleteTime(new Date());
        record.setUpdatedAt(new Date());
        PlcCommonJobStatusExample example = new PlcCommonJobStatusExample();
        example.createCriteria().andBusinessNoEqualTo(batchNo).andJobNameEqualTo(jobType);
        plcCommonJobStatusMapper.updateByExampleSelective(record,example);
    }

    /**
     * Get oss dp file info list.
     *
     * @param filePaths the file paths
     * @return the list
     */
    public List<String> getOssDPFileInfo(List<String> filePaths){
        List<String> fileInfo = new ArrayList<>();
        AliyunVaultContext.setAccount("bigdata");
        try{
            for(int i=0;i<filePaths.size();i++){
                InputStream inputStream = ossService.downloadFile(dpBucketName,filePaths.get(i));
                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                String str;
                while (true) {
                    str = reader.readLine();
                    if(str != null) {
                        fileInfo.add(str);
                    }else{
                        break;
                    }
                }
            }

        }catch (Exception e){
            throw new CjjClientException(1,"oss获取内容失败",e);
        }finally {
            AliyunVaultContext.removeAccount();
        }
        return fileInfo;

    }
}
