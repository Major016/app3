package cn.caijiajia.collection.service;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.collection.aifinfo.domain.PlcAifBlackProduction;
import cn.caijiajia.collection.aifinfo.domain.PlcAifBlackProductionExample;
import cn.caijiajia.collection.aifinfo.mapper.PlcAifBlackProductionMapper;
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
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
@Slf4j
public class AifDpService {
    @Autowired
    PlcCommonJobStatusMapper plcCommonJobStatusMapper;
    @Autowired
    Configs configs;
    @Autowired
    private OssService ossService;

    @Value("${dp.collection.oss.bucketName}")
    private String dpBucketName;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private PlcAifBlackProductionMapper plcAifBlackProductionMapper;

    public void aifOssSend(String ds){

        if(StringUtils.isEmpty(ds)){
            ds = DateUtil.format(DateUtil.offsetDay(DateUtil.date().toJdkDate(),-1) ,DateUtils.YMD);
        }
        Holder<String> holder = new Holder<>(ds);

        distributedLock.tryLock(CollectionConstants.AIF_DATA_JOB_KEY);
        try{
            PlcCommonJobStatusExample example = new PlcCommonJobStatusExample();
            example.createCriteria().andBusinessNoEqualTo(holder.get()).andJobNameEqualTo(CollectionConstants.AIF_DATA_JOB);
            List<PlcCommonJobStatus> plcCommonJobStatuses = plcCommonJobStatusMapper.selectByExample(example);
            if(!CollectionUtils.isEmpty(plcCommonJobStatuses)){
                if(JobStatus.FAIL.name().equals(plcCommonJobStatuses.get(0).getStatus())){
                    PlcCommonJobStatus plcCommonJobStatus = plcCommonJobStatuses.get(0);
                    plcCommonJobStatus.setStatus(JobStatus.RUNNING.name());
                    plcCommonJobStatus.setUpdatedAt(new Date());
                    plcCommonJobStatusMapper.updateByPrimaryKey(plcCommonJobStatus);
                    PlcAifBlackProductionExample example1 = new PlcAifBlackProductionExample();
                    example1.createCriteria().andBatchNoEqualTo(holder.get());
                    plcAifBlackProductionMapper.deleteByExample(example1);
                }else{
                    log.warn("aifOssSend跳过:{}",holder.get());
                    return;
                }
            }else{
                PlcCommonJobStatus record = new PlcCommonJobStatus();
                record.setBusinessNo(holder.get());
                record.setJobName(CollectionConstants.AIF_DATA_JOB);
                record.setCompleteTime(new Date());
                record.setCreatedAt(new Date());
                record.setUpdatedAt(new Date());
                record.setStatus(JobStatus.RUNNING.name());
                plcCommonJobStatusMapper.insert(record);
            }

            //获取oss文件
            String aifDataPath = configs.getAifDataFilePath()+"/"+CollectionConstants.AIF_DATA_DP_TABLE+"/ds="+holder.get();
            List<String> aifDataAddress = getOssDPFileAllPath(aifDataPath);
            if(CollectionUtils.isEmpty(aifDataAddress)){
                throw new CjjClientException(1,"文件不存在");
            }

            List<String> aifDataInfo = getOssDPFileInfo(aifDataAddress);

            List<PlcAifBlackProduction> aifBlackProductions = new ArrayList<>();
            aifDataInfo.stream().forEach(msg->{
                log.info(msg);
                String[] tempInfo = msg.split(",");
                PlcAifBlackProduction aifBlackProduction = new PlcAifBlackProduction();
                aifBlackProduction.setBatchNo(holder.get());
                aifBlackProduction.setUid(tempInfo[0]);
                aifBlackProduction.setIdNo(tempInfo[1]);
                aifBlackProduction.setIdNoType1(tempInfo[2]);
                aifBlackProduction.setIdNoType2(tempInfo[3]);
                aifBlackProduction.setCivilSubjectType(tempInfo[4]);
                aifBlackProduction.setIsCustomer(tempInfo[5]);
                aifBlackProduction.setBlackIndType1(tempInfo[6]);
                aifBlackProduction.setIdBackup(tempInfo[7]);
                aifBlackProduction.setBlackIndType2(tempInfo[8]);
                aifBlackProductions.add(aifBlackProduction);
            });
            List<List<PlcAifBlackProduction>> lists = SplitIndexUtil.groupListByQuantity(aifBlackProductions, 1000);

            lists.stream().forEach(productions -> {
                plcAifBlackProductionMapper.batchSaveInfo(productions);
            });

            updateJobStatus(ds,CollectionConstants.AIF_DATA_JOB,JobStatus.SUCCESS.name(),Long.valueOf(aifDataInfo.size()+""));

        }catch (Exception e){
            log.error("aif数据库入库异常",e);
            updateJobStatus(holder.get(),CollectionConstants.AIF_DATA_JOB,JobStatus.FAIL.name(), 0L);
            throw new CjjClientException(1,"aif数据库入库异常");
        }finally{
            distributedLock.unlock(CollectionConstants.AIF_DATA_JOB_KEY);
        }
    }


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
