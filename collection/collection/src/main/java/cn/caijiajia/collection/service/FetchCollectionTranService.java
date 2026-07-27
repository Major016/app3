package cn.caijiajia.collection.service;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collection.ares.domain.PlcFetchCollectBpmDownloadInfo;
import cn.caijiajia.collection.ares.domain.PlcFetchCollectBpmDownloadInfoExample;
import cn.caijiajia.collection.ares.domain.PlcFetchCollectBpmInfo;
import cn.caijiajia.collection.ares.domain.PlcFetchCollectBpmUidInfo;
import cn.caijiajia.collection.ares.mapper.PlcFetchCollectBpmDownloadInfoMapper;
import cn.caijiajia.collection.ares.mapper.PlcFetchCollectBpmDownloadLogMapper;
import cn.caijiajia.collection.ares.mapper.PlcFetchCollectBpmInfoMapper;
import cn.caijiajia.collection.ares.mapper.PlcFetchCollectBpmUidInfoMapper;
import cn.caijiajia.collection.bo.ExcelCollectPushAllBpmRgcjBo;
import cn.caijiajia.collection.bo.ExcelCollectPushAllBpmRgsmsBo;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.converter.CollectionBpmConverter;
import cn.caijiajia.collection.datahub.domain.*;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectPushAllBpmResultDiMapper;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectPushAllBpmRgcjDiMapper;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectPushAllBpmRglyDiMapper;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectPushAllBpmRgsmsDiMapper;
import cn.caijiajia.collection.util.Zip4jUtil;
import cn.caijiajia.oaplus.feignclient.OaplusAwsbpmFeignClient;
import cn.caijiajia.redis.client.RedisClient;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.io.File;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 带事务service
 */
@Slf4j
@Service
public class FetchCollectionTranService {

    /**
     * The Ads app collect push all bpm result di mapper.
     */
    @Autowired
    AdsAppCollectPushAllBpmResultDiMapper adsAppCollectPushAllBpmResultDiMapper;
    /**
     * The Plc fetch collect bpm info mapper.
     */
    @Autowired
    PlcFetchCollectBpmInfoMapper plcFetchCollectBpmInfoMapper;
    /**
     * The Plc fetch collect bpm uid info mapper.
     */
    @Autowired
    PlcFetchCollectBpmUidInfoMapper plcFetchCollectBpmUidInfoMapper;
    /**
     * The Ads app collect push all bpm rgcj di mapper.
     */
    @Autowired
    AdsAppCollectPushAllBpmRgcjDiMapper adsAppCollectPushAllBpmRgcjDiMapper;
    /**
     * The Ads app collect push all bpm rgly di mapper.
     */
    @Autowired
    AdsAppCollectPushAllBpmRglyDiMapper adsAppCollectPushAllBpmRglyDiMapper;
    /**
     * The Ads app collect push all bpm rgsms di mapper.
     */
    @Autowired
    AdsAppCollectPushAllBpmRgsmsDiMapper adsAppCollectPushAllBpmRgsmsDiMapper;
    /**
     * The Collection bpm converter.
     */
    @Autowired
    CollectionBpmConverter collectionBpmConverter;
    @Autowired
    private OssService ossService;
    @Value("${workphone.callrecords.oss.bucketName}")
    private String bucketName;
    /**
     * The Oaplus awsbpm feign client.
     */
    @Autowired
    OaplusAwsbpmFeignClient oaplusAwsbpmFeignClient;
    /**
     * The Plc fetch collect bpm download info mapper.
     */
    @Autowired
    PlcFetchCollectBpmDownloadInfoMapper plcFetchCollectBpmDownloadInfoMapper;
    @Autowired
    private Configs configs;
    /**
     * The Plc fetch collect bpm download log mapper.
     */
    @Autowired
    PlcFetchCollectBpmDownloadLogMapper plcFetchCollectBpmDownloadLogMapper;
    @Resource(name = "amqueHistory")
    private RedisClient redisClient;


    /**
     * Execute bpm.
     *
     * @param bpmInfo the bpm info
     */
    @Transactional(transactionManager = "transactionManager3",rollbackFor = Exception.class)
    public void executeBpm(PlcFetchCollectBpmInfo bpmInfo){
        List<PlcFetchCollectBpmUidInfo> uidList =plcFetchCollectBpmUidInfoMapper.selectByBpmNo(bpmInfo.getBpmNo());
        if(CollectionUtils.isEmpty(uidList)){
            //关闭bpm订单
            updateBpmStatus(bpmInfo.getProcessInstId(),"调用失败");
            bpmInfo.setStatus("SUCCESS");
            bpmInfo.setUpdatedAt(new Date());
            bpmInfo.setFailedReason("uid 为空");
            plcFetchCollectBpmInfoMapper.updateByPrimaryKey(bpmInfo);
        }else{
            List<String> logList = new ArrayList<>();
            //判断催记权限
            if(bpmInfo.getQueryType().contains("催收记录")){
                createFollowUpRecord(uidList,logList);
            }
            //判断录音权限
            if(bpmInfo.getQueryType().contains("催收录音")){
                createCallRecord(uidList,logList);
            }
            //判断短信权限
            if(bpmInfo.getQueryType().contains("短信")){
                createSmsRecord(uidList,logList);
            }
            String zipName = bpmInfo.getBpmNo()+"_log.txt";
            if(!CollectionUtils.isEmpty(logList)){
                //log文件上传
                String logMsg = String.join("\r\n",logList);
                String ossPath = getOssPath();
                FileUtil.writeUtf8String(logMsg, CollectionConstants.TMP_BPM_FOLDER+"/"+zipName);
                ossService.uploadFile(bucketName,ossPath,new File(CollectionConstants.TMP_BPM_FOLDER+"/"+zipName));
                //保存数据库
                PlcFetchCollectBpmDownloadInfo downloadInfo = new PlcFetchCollectBpmDownloadInfo();
                downloadInfo.setBpmNo(bpmInfo.getBpmNo());
                downloadInfo.setFileName(zipName);
                downloadInfo.setFileUrl(ossPath+"/"+zipName);
                downloadInfo.setDownloadId(IdUtil.fastSimpleUUID());
                plcFetchCollectBpmDownloadInfoMapper.insertSelective(downloadInfo);
            }
            PlcFetchCollectBpmDownloadInfoExample example = new PlcFetchCollectBpmDownloadInfoExample();
            example.createCriteria().andBpmNoEqualTo(bpmInfo.getBpmNo());
            List<PlcFetchCollectBpmDownloadInfo> downloadInfoList =plcFetchCollectBpmDownloadInfoMapper.selectByExample(example);
            List<PlcFetchCollectBpmDownloadInfo> logInfoList  = new ArrayList<>();
            if(!CollectionUtils.isEmpty(downloadInfoList)){
                logInfoList = downloadInfoList.stream().filter(item-> zipName.equals(item.getFileName())).collect(Collectors.toList());
            }
            //文件上传
            if(CollectionUtils.isEmpty(downloadInfoList)||(downloadInfoList.size()==1&&!CollectionUtils.isEmpty(logInfoList))){
                if(!CollectionUtils.isEmpty(logInfoList)){
                    //上传
                    uploadBpmFile(bpmInfo.getProcessInstId(),logInfoList);
                }
                updateBpmStatus(bpmInfo.getProcessInstId(),"调用失败");
            }else{
                //上传
                uploadBpmFile(bpmInfo.getProcessInstId(),downloadInfoList);
                //通知bpm成功
                updateBpmStatus(bpmInfo.getProcessInstId(),"调用成功");
            }
            //修改状态
            bpmInfo.setStatus("SUCCESS");
            bpmInfo.setUpdatedAt(new Date());
            plcFetchCollectBpmInfoMapper.updateByPrimaryKey(bpmInfo);
        }
    }

    /**
     * Update bpm status.
     *
     * @param instId the inst id
     * @param status the status
     */
    public void updateBpmStatus(String instId,String status){
        HashMap<String,String> param = new HashMap<>();
        param.put("processinstId",instId);
        param.put("actionName",status);
        param.put("uid",configs.getBpmUid());

        String result =oaplusAwsbpmFeignClient.getString("purChase.task.complete",param);
        log.info("bpm订单状态修改结果:{}",result);
    }


    /**
     * Upload bpm file.
     *
     * @param instId           the inst id
     * @param downloadInfoList the download info list
     */
    public void uploadBpmFile(String instId,List<PlcFetchCollectBpmDownloadInfo> downloadInfoList){
        HashMap<String,String> param = new HashMap<>();
        param.put("processInstId",instId);
        List<Map<String,String>> files = new ArrayList<>();
        downloadInfoList.stream().forEach(item->{
            Map<String,String> map = new HashMap<>();
            map.put("fileName",item.getFileName());
            map.put("fileId",item.getDownloadId());
            files.add(map);
        });
        param.put("files", JSONObject.toJSONString(files));
        String result = oaplusAwsbpmFeignClient.postString("collection.file.update",param);
        log.info("bpm文件上传结果:{}",result);
    }



    /**
     * Create follow up record.
     *
     * @param uidList the uid list
     * @param logList the log list
     */
    public void createFollowUpRecord(List<PlcFetchCollectBpmUidInfo> uidList,List<String> logList){
        String bpmNo = uidList.get(0).getBpmNo();
        String zipName = bpmNo+"_催记.zip";
        List<String> fileList = new ArrayList<>();
        //判断有没有催记数据
        AdsAppCollectPushAllBpmRgcjDiExample countExample = new AdsAppCollectPushAllBpmRgcjDiExample();
        countExample.createCriteria().andDjbhEqualTo(bpmNo);
        int num =adsAppCollectPushAllBpmRgcjDiMapper.countByExample(countExample);
        if(num==0){
            logList.add("错误：该工单下无任何催记数据，催记文件生成失败！");
            return;
        }
        uidList.stream().forEach(uidInfo->{
            AdsAppCollectPushAllBpmRgcjDiExample example = new AdsAppCollectPushAllBpmRgcjDiExample();
            example.createCriteria().andDjbhEqualTo(uidInfo.getBpmNo()).andUidEqualTo(uidInfo.getUid());
            List<AdsAppCollectPushAllBpmRgcjDi> list =adsAppCollectPushAllBpmRgcjDiMapper.selectByExample(example);
            if(CollectionUtils.isEmpty(list)){
                logList.add("错误：客户"+uidInfo.getUid()+"无催记数据，文件生成失败！");
            }else{
                try{
                    //生成催记文件
                    List<ExcelCollectPushAllBpmRgcjBo> bos =collectionBpmConverter.toExcelCollectPushAllBpmRgcjBo(list);
                    String fileName = CollectionConstants.TMP_BPM_FOLDER+"/"+uidInfo.getBpmNo()+"_"+uidInfo.getUid()+"_催记.xlsx";
                    EasyExcel.write(fileName, ExcelCollectPushAllBpmRgcjBo.class).sheet("催记").doWrite(bos);
                    fileList.add(fileName);
                }catch (Exception e){
                    logList.add("错误：客户"+uidInfo.getUid()+"催记文件生成失败！");
                    log.warn("createFollowUpRecord:{}",uidInfo.getUid(),e);
                }

            }
        });
        if(CollectionUtils.isEmpty(fileList)){
            logList.add("错误：该工单催记文件生成失败！");
            return;
        }
        //进行打包
        Zip4jUtil.zipFiles(fileList,CollectionConstants.TMP_BPM_FOLDER+"/"+zipName);
        String ossPath = getOssPath();
        //上传oss
        ossService.uploadFile(bucketName,ossPath,new File(CollectionConstants.TMP_BPM_FOLDER+"/"+zipName));
        //保存数据库
        PlcFetchCollectBpmDownloadInfo downloadInfo = new PlcFetchCollectBpmDownloadInfo();
        downloadInfo.setBpmNo(bpmNo);
        downloadInfo.setFileName(zipName);
        downloadInfo.setFileUrl(ossPath+"/"+zipName);
        downloadInfo.setDownloadId(IdUtil.fastSimpleUUID());
        plcFetchCollectBpmDownloadInfoMapper.insertSelective(downloadInfo);
        FileUtil.clean(CollectionConstants.TMP_BPM_FOLDER);
    }


    /**
     * Create sms record.
     *
     * @param uidList the uid list
     * @param logList the log list
     */
    public void createSmsRecord(List<PlcFetchCollectBpmUidInfo> uidList,List<String> logList){
        String bpmNo = uidList.get(0).getBpmNo();
        String zipName = bpmNo+"_短信.zip";
        List<String> fileList = new ArrayList<>();
        //判断有没有催记数据
        AdsAppCollectPushAllBpmRgsmsDiExample countExample = new AdsAppCollectPushAllBpmRgsmsDiExample();
        countExample.createCriteria().andDjbhEqualTo(bpmNo);
        int num =adsAppCollectPushAllBpmRgsmsDiMapper.countByExample(countExample);
        if(num==0){
            logList.add("错误：该工单下无任何短信数据，短信文件生成失败！");
            return;
        }
        uidList.stream().forEach(uidInfo->{
            AdsAppCollectPushAllBpmRgsmsDiExample example = new AdsAppCollectPushAllBpmRgsmsDiExample();
            example.createCriteria().andDjbhEqualTo(uidInfo.getBpmNo()).andUidEqualTo(uidInfo.getUid());
            List<AdsAppCollectPushAllBpmRgsmsDi> list =adsAppCollectPushAllBpmRgsmsDiMapper.selectByExampleWithBLOBs(example);
            if(CollectionUtils.isEmpty(list)){
                logList.add("错误：客户"+uidInfo.getUid()+"无短信数据，文件生成失败！");
            }else{
                try{
                    //生成催记文件
                    List<ExcelCollectPushAllBpmRgsmsBo> bos =collectionBpmConverter.toExcelCollectPushAllBpmRgsmsBo(list);
                    String fileName = CollectionConstants.TMP_BPM_FOLDER+"/"+uidInfo.getBpmNo()+"_"+uidInfo.getUid()+"_短信.xlsx";
                    EasyExcel.write(fileName, ExcelCollectPushAllBpmRgsmsBo.class).sheet("短信").doWrite(bos);
                    fileList.add(fileName);
                }catch (Exception e){
                    logList.add("错误：客户"+uidInfo.getUid()+"短信文件生成失败！");
                    log.warn("createFollowUpRecord:{}",uidInfo.getUid(),e);
                }
            }
        });
        if(CollectionUtils.isEmpty(fileList)){
            logList.add("错误：该工单短信文件生成失败！");
            return;
        }
        //进行打包
        Zip4jUtil.zipFiles(fileList,CollectionConstants.TMP_BPM_FOLDER+"/"+zipName);
        String ossPath = getOssPath();
        //上传oss
        ossService.uploadFile(bucketName,ossPath,new File(CollectionConstants.TMP_BPM_FOLDER+"/"+zipName));
        //保存数据库
        PlcFetchCollectBpmDownloadInfo downloadInfo = new PlcFetchCollectBpmDownloadInfo();
        downloadInfo.setBpmNo(bpmNo);
        downloadInfo.setFileName(zipName);
        downloadInfo.setFileUrl(ossPath+"/"+zipName);
        downloadInfo.setDownloadId(IdUtil.fastSimpleUUID());
        plcFetchCollectBpmDownloadInfoMapper.insertSelective(downloadInfo);
        FileUtil.clean(CollectionConstants.TMP_BPM_FOLDER);
    }


    /**
     * Create call record.
     *
     * @param uidList the uid list
     * @param logList the log list
     */
    public void createCallRecord(List<PlcFetchCollectBpmUidInfo> uidList,List<String> logList){
        String bpmNo = uidList.get(0).getBpmNo();
        List<String> fileList = new ArrayList<>();
        //判断有没有催记数据
        AdsAppCollectPushAllBpmRglyDiExample countExample = new AdsAppCollectPushAllBpmRglyDiExample();
        countExample.createCriteria().andDjbhEqualTo(bpmNo);
        int num =adsAppCollectPushAllBpmRglyDiMapper.countByExample(countExample);
        if(num==0){
            logList.add("错误：该工单下无任何调取的录音数据，录音调取失败！");
            return;
        }
        uidList.stream().forEach(uidInfo->{
            AdsAppCollectPushAllBpmRglyDiExample example = new AdsAppCollectPushAllBpmRglyDiExample();
            example.createCriteria().andDjbhEqualTo(uidInfo.getBpmNo()).andUidEqualTo(uidInfo.getUid());
            List<AdsAppCollectPushAllBpmRglyDi> list =adsAppCollectPushAllBpmRglyDiMapper.selectByExample(example);
            if(CollectionUtils.isEmpty(list)){
                logList.add("错误：客户"+uidInfo.getUid()+"无录音数据，录音调取失败！");
            }else{
                //下载录音并打包
                zipCallRecord(list,uidInfo,logList);
            }
        });
        FileUtil.clean(CollectionConstants.TMP_BPM_FOLDER);
    }

    /**
     * Zip call record.
     *
     * @param list    the list
     * @param uidInfo the uid info
     * @param logList the log list
     */
    public void zipCallRecord(List<AdsAppCollectPushAllBpmRglyDi> list,PlcFetchCollectBpmUidInfo uidInfo,List<String> logList){
        List<String> fileList = new ArrayList<>();
        list.stream().forEach(item->{
            InputStream inputStream = retryDownLoad(item);
            if(inputStream==null){
                logList.add("错误：客户"+uidInfo.getUid()+"，催记编号"+item.getCallId()+"，录音调取失败！");
            }else{
                String prefix = FileNameUtil.getSuffix(item.getRecordFileUrl());
                String fileName= CollectionConstants.TMP_BPM_FOLDER+"/"+item.getUid()+"_"+item.getCallId()+"."+prefix;
                FileUtil.writeFromStream(inputStream, fileName);
                fileList.add(fileName);
            }

        });
        String zipName = uidInfo.getBpmNo()+"_"+uidInfo.getUid()+"_录音.zip";
        if(CollectionUtils.isEmpty(fileList)){
            logList.add("错误：客户"+uidInfo.getUid()+"，录音打包失败！");
        }else{
            //进行打包
            Zip4jUtil.zipFiles(fileList,CollectionConstants.TMP_BPM_FOLDER+"/"+zipName);
            String ossPath = getOssPath();
            //上传oss
            ossService.uploadFile(bucketName,ossPath,new File(CollectionConstants.TMP_BPM_FOLDER+"/"+zipName));
            //保存数据库
            PlcFetchCollectBpmDownloadInfo downloadInfo = new PlcFetchCollectBpmDownloadInfo();
            downloadInfo.setBpmNo(uidInfo.getBpmNo());
            downloadInfo.setFileName(zipName);
            downloadInfo.setFileUrl(ossPath+"/"+zipName);
            downloadInfo.setDownloadId(IdUtil.fastSimpleUUID());
            plcFetchCollectBpmDownloadInfoMapper.insertSelective(downloadInfo);
            FileUtil.clean(CollectionConstants.TMP_BPM_FOLDER);
        }

    }

    private InputStream retryDownLoad(AdsAppCollectPushAllBpmRglyDi item){
        int retryCount = 0;
        int maxRetries = 3;
        while (retryCount<maxRetries) {
            try {
                return ossService.downloadFile(item.getBucketName(), item.getRecordFileUrl());
            } catch (Exception e) {
                log.warn("重试下载失败,桶名:{},路径:{}",item.getBucketName(),item.getRecordFileUrl(),e);
                retryCount++;
                log.info("重试第 " + retryCount + " 次");
                if (retryCount >= maxRetries) {
                    return null; // 达到最大重试次数后抛出异常
                }
            }
        }
        return null;

    }

    /**
     * Get oss path string.
     *
     * @return the string
     */
    public String getOssPath(){
        return "bpm/"+ DateUtil.today();
    }


}
