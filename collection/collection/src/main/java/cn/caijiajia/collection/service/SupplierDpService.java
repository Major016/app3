package cn.caijiajia.collection.service;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.collection.ares.domain.*;
import cn.caijiajia.collection.ares.mapper.*;
import cn.caijiajia.collection.bo.sftp.SftpServer;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.dto.SendEmalMsgReq;
import cn.caijiajia.collection.dto.SupplierFilePath;
import cn.caijiajia.collection.dto.SupplierOssPath;
import cn.caijiajia.collection.service.sftp.SftpService;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.SFTPUtil;
import cn.caijiajia.collection.util.Zip4jUtil;
import cn.caijiajia.collection.util.rsa.SplitIndexUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.redis.client.DistributedLock;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.fastjson.JSON;
import com.csvreader.CsvWriter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.io.*;
import java.nio.charset.Charset;
import java.util.*;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Collectors;

@Component
@Slf4j
public class SupplierDpService {

    private final static String lawsuitFileJob="LAWSUIT_FILE_JOB";
    private final static String lawsuitOssJob="LAWSUIT_OSS_JOB";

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

    private final static String outsourceInfoTable="ads_app_collect_push_outsource_info_month_di";
    private final static String outsourceCaseInfoTable="ads_app_collect_push_outsource_case_info_month_di";
    private final static String outsourceOrderRepayment="ads_app_collect_push_outsource_order_repayment_month_di";
    private final static String outsourceOssTable="ads_app_collect_push_outsource_lawsuit_path_month_di";

    private static final String lawsuitFileSendKey="collection:lawsuitFileSend:job:lock:";

    private static final String[] caseInfoHead={"借款订单号","资方订单号","用户ID","资金方","姓名","性别","民族","身份证号码","手机号","户籍地址",
            "借款合同签署日期","借款金额","借款日期","开户行","收款银行卡卡号","期数","合同年利率","首逾日期","逾期天数","已还期数","最后一次还款时间","剩余本金","未还利息","未还担保费",
            "剩余滞纳金","剩余罚息","实际代偿金额","最后一次代偿日期","担保机构全称","主体","委案机构","委案机构的公司代码","批次号"};
    private static final String[] repaymentHead={"借款订单号","用户ID","分期计划号","期数","到期还款日","当期应还本金","当期应还利息","当期应还担保费",
            "当期应还滞纳金","当期应还罚息","当期应还小计","当期已还本金","当期已还利息","当期已还担保费","当期已还滞纳金","当期已还罚息","当期已还小计",
            "当期最新还款日期","还款方式","当期逾期阶段","分期计划状态","委案机构的公司代码","批次号"};
    @Autowired
    SupCaseInfoMapper supCaseInfoMapper;
    @Autowired
    SupMaterialInfoMapper supMaterialInfoMapper;
    private static final String pwdCode="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789~!@#$%^-+";
    @Autowired
    PlcOutSourceCompanyMapper plcOutSourceCompanyMapper;
    @Autowired
    SftpService sftpService;

    private final static String DEFAULT_ID = "0000-0000-0000-0000";

    private final static String EMAIL_TRIGGER="SUPPLIER_SEND_FILE";

    private final static String EMAIL_EXCHANGE="collection.exechange.supplierSendFile";
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;


    /**
     * 诉讼材料推送
     */
    public void lawsuitFileSend(String supplierList){
        //校验目录
        checkMkdir(CollectionConstants.TMP_SUPPLIER_FOLDER);
        //拼分区
        String ds = DateUtils.convert2Str(new Date(), "yyyyMM")+configs.getLawsuitFileDay();
        //拼地址
        String outSourceInfoPath = configs.getLawsuitFilePath()+"/"+outsourceInfoTable+"/ds="+ds;
        //下载文件 获取流水号
        List<String> realFileAddress = getOssDPFileAllPath(outSourceInfoPath);
        if(realFileAddress.size()==0){
            throw new CjjClientException(1,"文件不存在");
        }
        List<String> fileInfo = getOssDPFileInfo(realFileAddress);
        if(fileInfo.size()==0){
            throw new CjjClientException(1,"文件内容为空");
        }
        String batchno = (fileInfo.get(0).split(","))[3];
        distributedLock.tryLock(lawsuitFileSendKey);
        try{
            PlcCommonJobStatusExample example = new PlcCommonJobStatusExample();
            example.createCriteria().andBusinessNoEqualTo(batchno).andJobNameEqualTo(lawsuitFileJob);
            List<PlcCommonJobStatus> plcCommonJobStatuses = plcCommonJobStatusMapper.selectByExample(example);
            if(CollectionUtils.isEmpty(plcCommonJobStatuses)){
                PlcCommonJobStatus record = new PlcCommonJobStatus();
                record.setBusinessNo(batchno);
                record.setJobName(lawsuitFileJob);
                record.setCompleteTime(new Date());
                record.setCreatedAt(new Date());
                record.setUpdatedAt(new Date());
                record.setStatus("RUNNING");
                plcCommonJobStatusMapper.insert(record);

                //入库sup_case_info表

                List<SupCaseInfo> recordDataList = new ArrayList<>();
                fileInfo.stream().forEach(msg->{
                    String[] caseInfo = msg.split(",");
                    SupCaseInfo supCaseInfo = new SupCaseInfo();
                    supCaseInfo.setStatus(1);
                    supCaseInfo.setOrderNo(caseInfo[0]);
                    supCaseInfo.setUid(caseInfo[1]);
                    supCaseInfo.setSupperCode(caseInfo[2]);
                    supCaseInfo.setBatchNo(caseInfo[3]);
                    recordDataList.add(supCaseInfo);
                });
                List<List<SupCaseInfo>> lists = SplitIndexUtil.groupListByQuantity(recordDataList, 1000);
                //文件入库
                lists.stream().forEach(supCaseInfos -> {
                    supCaseInfoMapper.batchSupCaseInfo(supCaseInfos);
                });
            }else{
                //后续判断重跑等等
                if("FAIL".equals(plcCommonJobStatuses.get(0).getStatus())){
                    PlcCommonJobStatus plcCommonJobStatus = plcCommonJobStatuses.get(0);
                    plcCommonJobStatus.setStatus("RUNNING");
                    plcCommonJobStatusMapper.updateByPrimaryKey(plcCommonJobStatus);
                }else{
                    log.warn("跳过");
                    return;
                }
            }
        }finally {
            distributedLock.unlock(lawsuitFileSendKey);
        }
        Map<String, SupplierFilePath> supplierFilePaths =new HashMap<>();
        Map<String, SupplierFilePath> zipFilePaths =new HashMap<>();


        try{
            //下载文件-委案材料推送表
            String outSourceCaseInfoPath = configs.getLawsuitFilePath()+"/"+outsourceCaseInfoTable+"/ds="+ds;
            List<String> realFileAddressCaseInfo = getOssDPFileAllPath(outSourceCaseInfoPath);
            if(realFileAddressCaseInfo.size()==0){
                throw new CjjClientException(1,"委案材料推送表文件不存在");
            }
            List<String> fileInfoCaseInfo = getOssDPFileInfo(realFileAddressCaseInfo);
            if(fileInfoCaseInfo.size()==0){
                throw new CjjClientException(1,"委案材料推送表文件内容为空");
            }

            //下载文件-还款详情推送表
            String outSourceRepaymentPath = configs.getLawsuitFilePath()+"/"+outsourceOrderRepayment+"/ds="+ds;
            List<String> realFileAddressRepayment = getOssDPFileAllPath(outSourceRepaymentPath);
            if(realFileAddressRepayment.size()==0){
                throw new CjjClientException(1,"还款详情推送表文件不存在");
            }
            List<String> fileInfoRepayment = getOssDPFileInfo(realFileAddressRepayment);
            if(fileInfoCaseInfo.size()==0){
                throw new CjjClientException(1,"还款详情推送表文件内容为空");
            }

            //根据机构代码拆分
            Map<String,List<String>> caseInfoMap = createListBySupplier(fileInfoCaseInfo,31);
            Map<String,List<String>> repayMap = createListBySupplier(fileInfoRepayment,21);

            //生成文件
            caseInfoMap.forEach((key,value)->{
                try{
                    String filePath = createCsv(caseInfoHead,value,key,"资产处置委案明细");
                    SupplierFilePath supplierFilePath = supplierFilePaths.get(key);
                    if(supplierFilePath==null){
                        supplierFilePath = new SupplierFilePath();
                    }
                    supplierFilePath.setCaseInfoPath(filePath);
                    supplierFilePaths.put(key,supplierFilePath);
                }catch (Exception e){
                    log.error("资产处置委案明细生成文件失败",e);
                    updateSupCaseInfo(batchno,key,3,"资产处置委案明细创建文件失败");
                }

            });
            repayMap.forEach((key,value)->{
                try {
                    String filePath = createCsv(repaymentHead, value, key, "订单还款详情明细");
                    SupplierFilePath supplierFilePath = supplierFilePaths.get(key);
                    if (supplierFilePath == null) {
                        supplierFilePath = new SupplierFilePath();
                    }
                    supplierFilePath.setRepaymentPath(filePath);
                    supplierFilePaths.put(key, supplierFilePath);
                }catch (Exception e){
                    log.error("订单还款详情明细创建文件失败",e);
                    updateSupCaseInfo(batchno,key,3,"订单还款详情明细创建文件失败");
                }
            });
            //生成加密的zip

            supplierFilePaths.forEach((key,value)->{
                try{

                    SupplierFilePath supplierFilePath = createFileZip(key,value);
                    zipFilePaths.put(key,supplierFilePath);

                }catch (Exception e){
                    log.error("生成zip文件失败:{}",key,e);
                    updateSupCaseInfo(batchno,key,3,"生成zip文件失败");
                }
            });
            log.info("supplierFilePaths:{}",supplierFilePaths);
            if(zipFilePaths.size()==0){
                throw new CjjClientException(1,"生成zip文件为空");
            }
        }catch (Exception e){
            log.error("诉讼材料推送推送异常",e);
            updateJobStatus(batchno,lawsuitFileJob,"FAIL",0L);
            throw e;
        }

        //上传sftp
        zipFilePaths.forEach((key,value)->{
            try{
                if(StringUtils.isEmpty(supplierList)||Arrays.asList(supplierList.split(",")).contains(key)) {
                    uploadFileSftp(key, value);
                    updateSupCaseInfo(batchno, key, 2, "");
                }
            }catch (Exception e){
                log.error("{}:sftp文件上传失败,error",key,e);
                updateSupCaseInfo(batchno,key,3,"sftp文件上传失败");
            }
        });

        //更新状态
        updateJobStatus(batchno,lawsuitFileJob,"SUCCESS",Long.valueOf(getSupCaseInfoSizeByStatus(batchno,2)+""));
        //删除文件
        cleanDir(CollectionConstants.TMP_SUPPLIER_FOLDER);


    }

    public void cleanDir(String path){
        try{
            File directory = new File( path);
            FileUtils.cleanDirectory(directory);
        }catch (Exception e){
            log.warn("清理文件失败");
        }

    }

    public void checkMkdir(String path){
        File folder = new File(path);
        if (!folder.exists()) {
            try {
                folder.mkdirs();
            } catch (Exception e) {
                throw new CjjServerException(e);
            }
        }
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
    public void updateSupCaseInfo(String batchNo,String supplierCode,int status,String msg){
        //更新记录
        SupCaseInfo supCaseInfo = new SupCaseInfo();
        supCaseInfo.setStatus(status);
        supCaseInfo.setRemark(msg);
        SupCaseInfoExample example = new SupCaseInfoExample();
        example.createCriteria().andBatchNoEqualTo(batchNo).andSupperCodeEqualTo(supplierCode);
        supCaseInfoMapper.updateByExampleSelective(supCaseInfo,example);
    }

    public int getSupCaseInfoSizeByStatus(String batchNo,int status){
        SupCaseInfo supCaseInfo = new SupCaseInfo();
        supCaseInfo.setStatus(status);
        supCaseInfo.setBatchNo(batchNo);
        SupCaseInfoExample example = new SupCaseInfoExample();
        example.createCriteria().andBatchNoEqualTo(batchNo).andStatusEqualTo(status);
        return supCaseInfoMapper.selectByExample(example).size();
    }

    public int getSupMaterialInfoSizeByStatus(String batchNo,int status){
        SupMaterialInfo supMaterialInfo = new SupMaterialInfo();
        supMaterialInfo.setStatus(status);
        supMaterialInfo.setBatchNo(batchNo);
        SupMaterialInfoExample example = new SupMaterialInfoExample();
        example.createCriteria().andBatchNoEqualTo(batchNo).andStatusEqualTo(status);
        return supMaterialInfoMapper.selectByExample(example).size();
    }



    public void uploadFileSftp(String supplierCode,SupplierFilePath supplierFilePath)throws Exception{
        PlcOutSourceCompanyExample example = new PlcOutSourceCompanyExample();
        example.createCriteria().andCompanyCodeEqualTo(supplierCode);
        List<PlcOutSourceCompany> plcOutSourceCompanies = plcOutSourceCompanyMapper.selectByExample(example);

        SftpServer sftpServer = SftpServer.builder()
                .host(plcOutSourceCompanies.get(0).getSftpHost())
                .port(Integer.parseInt(plcOutSourceCompanies.get(0).getSftpPort()))
                .username(plcOutSourceCompanies.get(0).getSftpAccount())
                .password(plcOutSourceCompanies.get(0).getSftpPassword())
                .build();
        InputStream zipInput = new FileInputStream(supplierFilePath.getZipPath());
        File file = new File(supplierFilePath.getZipPath());
        sftpService.uploadForIs(sftpServer,zipInput,plcOutSourceCompanies.get(0).getSftpPath(),file.getName());
        //发邮件
        SendEmalMsgReq sendEmalMsgReq = new SendEmalMsgReq();
        sendEmalMsgReq.setEmail(plcOutSourceCompanies.get(0).getContactEmail());
        sendEmalMsgReq.setTrigger(EMAIL_TRIGGER);
        sendEmalMsgReq.setUid(DEFAULT_ID);
        sendEmalMsgReq.setSupplierName(plcOutSourceCompanies.get(0).getCompanyName());
        sendEmalMsgReq.setZipName(file.getName());
        sendEmalMsgReq.setPassword(supplierFilePath.getPassword());

        rabbitTemplate.convertAndSend(EMAIL_EXCHANGE, null, JSON.toJSONString(sendEmalMsgReq));
    }

    public SupplierFilePath createFileZip(String supplierCode, SupplierFilePath supplierFilePaths){
        String companyName = supCaseInfoMapper.getCompanyName(supplierCode);
        //资产处置数据材料+dat日期+供应商名称+区分数.zip
        String fileName = "资产处置数据材料" + DateUtils.convert2Str(new Date(), DateUtils.YMDHMS) + companyName + RandomUtil.randomNumbers(4) + ".zip";
        String zipFilePath = CollectionConstants.TMP_SUPPLIER_FOLDER + "/" + fileName;
        List<String> list = new ArrayList<>();
        if(StringUtils.isEmpty(supplierFilePaths.getCaseInfoPath())){
            throw new CjjClientException(1,"资产处置委案明细文件缺失"+supplierCode);
        }
        if(StringUtils.isEmpty(supplierFilePaths.getRepaymentPath())){
            throw new CjjClientException(1,"订单还款详情明细文件缺失"+supplierCode);
        }
        list.add(supplierFilePaths.getCaseInfoPath());
        list.add(supplierFilePaths.getRepaymentPath());
        String pwd = RandomUtil.randomString(pwdCode, 10);
        supplierFilePaths.setPassword(pwd);
        Zip4jUtil.zipFilesWithPassword(list, zipFilePath, pwd);
        supplierFilePaths.setZipPath(zipFilePath);
        supplierFilePaths.setCompanyName(companyName);
        return supplierFilePaths;


    }

    public String createCsv(String[] head,List<String> content,String supplierCode,String fileType){
        //根据供应商编号查名字
        String companyName = supCaseInfoMapper.getCompanyName(supplierCode);
        if(StringUtils.isEmpty(companyName)){
            throw new CjjClientException(1,"商户名字为空："+supplierCode);
        }
        String fileName = fileType+DateUtils.convert2Str(new Date(),DateUtils.YMDHMS)+companyName+ RandomUtil.randomNumbers(4)+".csv";
        File dataFile = null;
        CsvWriter csvWriter = null;
        try{
            dataFile = new File(CollectionConstants.TMP_SUPPLIER_FOLDER+"/"+fileName);
            csvWriter = new CsvWriter(dataFile.getCanonicalPath(), ',', Charset.forName("GBK"));
            csvWriter.writeRecord(head);
            for(int i=0;i<content.size();i++){
                csvWriter.writeRecord(content.get(i).split(","));
            }
            return dataFile.getCanonicalPath();
        }catch (Exception e){
            throw new CjjClientException(1,"生成csv文件失败："+fileName);
        }finally {
            if (csvWriter != null) {
                csvWriter.close();
            }
        }
    }

    public Map<String,List<String>> createListBySupplier(List<String> listInfo,int index){
        Map<String,List<String>> supplierContent = new HashMap<>();
        listInfo.stream().forEach(info->{
            String[] infos = info.split(",");
            String supplierCode = infos[index];
            log.info("supplierCode:{},info:{}",supplierCode,info);
            List<String> list =supplierContent.get(supplierCode);
            if(CollectionUtils.isEmpty(list)){
                list = new ArrayList<>();
            }
            list.add(info);
            supplierContent.put(supplierCode,list);
        });
        return supplierContent;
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


    /**
     * 诉讼文件推送
     */
    public void lawsuitOssSend(){
        //校验目录
        checkMkdir(CollectionConstants.TMP_SUPPLIER_FOLDER_OSS);
        //拼分区
        String ds = DateUtils.convert2Str(new Date(), "yyyyMM")+configs.getLawsuitOssDay();
        //拼地址
        String outSourceInfoPath = configs.getLawsuitFilePath()+"/"+outsourceOssTable+"/ds="+ds;
        //下载文件 获取流水号
        List<String> realFileAddress = getOssDPFileAllPath(outSourceInfoPath);
        if(realFileAddress.size()==0){
            throw new CjjClientException(1,"文件不存在");
        }
        List<String> fileInfo = getOssDPFileInfo(realFileAddress);
        if(fileInfo.size()==0){
            throw new CjjClientException(1,"文件内容为空");
        }
        String batchno = (fileInfo.get(0).split(","))[7];
        distributedLock.tryLock(lawsuitFileSendKey);
        try{
            PlcCommonJobStatusExample example = new PlcCommonJobStatusExample();
            example.createCriteria().andBusinessNoEqualTo(batchno).andJobNameEqualTo(lawsuitOssJob);
            List<PlcCommonJobStatus> plcCommonJobStatusList = plcCommonJobStatusMapper.selectByExample(example);
            if(CollectionUtils.isEmpty(plcCommonJobStatusList)){
                PlcCommonJobStatus record = new PlcCommonJobStatus();
                record.setBusinessNo(batchno);
                record.setJobName(lawsuitOssJob);
                record.setCreatedAt(new Date());
                record.setUpdatedAt(new Date());
                record.setStatus("RUNNING");
                plcCommonJobStatusMapper.insert(record);

                //sup_material_info

                List<SupMaterialInfo> recordDataList = new ArrayList<>();
                fileInfo.stream().forEach(msg->{
                    String[] materialInfo = msg.split(",");
                    SupMaterialInfo supMaterialInfo = new SupMaterialInfo();
                    supMaterialInfo.setOssUrl(materialInfo[0]);
                    supMaterialInfo.setOssBucket(materialInfo[1]);
                    supMaterialInfo.setFileName(materialInfo[2]);
                    supMaterialInfo.setSupperCode(materialInfo[3]);
                    supMaterialInfo.setOrderNo(materialInfo[4]);
                    supMaterialInfo.setUid(materialInfo[5]);
                    supMaterialInfo.setBatchNo(materialInfo[7]);
                    supMaterialInfo.setStatus(1);
                    recordDataList.add(supMaterialInfo);
                });
                List<List<SupMaterialInfo>> lists = SplitIndexUtil.groupListByQuantity(recordDataList, 1000);
                //文件入库
                lists.stream().forEach(supMaterialInfos -> {
                    supMaterialInfoMapper.batchMaterialInfo(supMaterialInfos);
                });
            }else{
                //后续判断重跑等等
                if("FAIL".equals(plcCommonJobStatusList.get(0).getStatus())){
                    PlcCommonJobStatus plcCommonJobStatus = plcCommonJobStatusList.get(0);
                    plcCommonJobStatus.setStatus("RUNNING");
                    plcCommonJobStatusMapper.updateByPrimaryKey(plcCommonJobStatus);

                }else{
                    log.warn("跳过");
                    return;
                }
            }
        }finally {
            distributedLock.unlock(lawsuitFileSendKey);
        }
        Map<String, SupplierOssPath> supplierOssPathMap =new HashMap<>();
        //自定义ForkJoinPool
        ForkJoinPool fileThreadPool = new ForkJoinPool(6);
        try{
            SupMaterialInfoExample example = new SupMaterialInfoExample();
            example.createCriteria().andBatchNoEqualTo(batchno).andStatusEqualTo(1);
            List<SupMaterialInfo> supMaterialInfos = supMaterialInfoMapper.selectByExample(example);


            //下载文件
            fileThreadPool.submit(()->{
                supMaterialInfos.parallelStream().forEach(supMaterialInfo -> {
                        try{
                            log.info("start:" + supMaterialInfo.getFileName() + Thread.currentThread());
                            //拼文件地址
                            String filePath = CollectionConstants.TMP_SUPPLIER_FOLDER_OSS+"/"+supMaterialInfo.getFileName()+getSuffix(supMaterialInfo.getOssUrl());
                            File ossFile = new File(filePath);
                            InputStream inputStream = ossService.downloadFile(supMaterialInfo.getOssBucket(),supMaterialInfo.getOssUrl());
                            FileUtils.copyInputStreamToFile(inputStream, ossFile);
                            supMaterialInfo.setStatus(4);
                        }catch (Exception e){
                            log.error("下载文件失败：{}",supMaterialInfo,e);
                            supMaterialInfo.setStatus(3);
                            String msg = e.getMessage();
                            if(msg.length()>200){
                                msg = msg.substring(200);
                            }
                            supMaterialInfo.setRemark(msg);
                        }
                        supMaterialInfoMapper.updateByPrimaryKeySelective(supMaterialInfo);
                });
            }).join();

            //打包文件生成压缩文件
            SupMaterialInfoExample downloadExample = new SupMaterialInfoExample();
            downloadExample.createCriteria().andBatchNoEqualTo(batchno).andStatusEqualTo(4);
            List<SupMaterialInfo> downloadList = supMaterialInfoMapper.selectByExample(downloadExample);
            Map<String,List<SupMaterialInfo>> mapSupMaterial = downloadList.stream().collect(Collectors.groupingBy(SupMaterialInfo::getSupperCode));
            for (Map.Entry<String, List<SupMaterialInfo>> entry : mapSupMaterial.entrySet()) {
                String supplierCode = entry.getKey();
                List<SupMaterialInfo> list = entry.getValue();
                //生成zip文件并上传
                createOssZip(supplierCode,list,supplierOssPathMap);
            }

            //上传sftp并发送信息
            supplierOssPathMap.forEach((key,value)->{
                try{
                    uploadOssSftp(key,value);
                    updateMaterialInfo(batchno,key,2,"");
                }catch (Exception e){
                    log.error("{}:sftp文件上传失败,error",key,e);
                    updateMaterialInfo(batchno,key,3,"sftp文件上传失败");
                }


            });

            //更新状态
            updateJobStatus(batchno,lawsuitOssJob,"SUCCESS",Long.valueOf(getSupMaterialInfoSizeByStatus(batchno,2)+""));
            //删除文件
            cleanDir(CollectionConstants.TMP_SUPPLIER_FOLDER_OSS);

        }catch (Exception e){
            log.error("诉讼材文件送推送异常",e);
            updateJobStatus(batchno,lawsuitOssJob,"FAIL",0L);

            throw new CjjClientException(1,"诉讼文件推送推送异常");

        }finally {
            fileThreadPool.shutdown();
        }


    }

    public void createOssZip(String supplierCode,List<SupMaterialInfo> list,Map<String, SupplierOssPath> supplierOssPathMap){
        SupplierOssPath supplierOssPath = new SupplierOssPath();

        List<List<SupMaterialInfo>> lists = SplitIndexUtil.groupListByQuantity(list, 100);
        //资产处置图文材料20220708001景明律所1001(N-M).zip
        String pwd = RandomUtil.randomString(pwdCode, 10);
        String companyName = supCaseInfoMapper.getCompanyName(supplierCode);
        String fileName = "资产处置图文材料" + DateUtils.convert2Str(new Date(), DateUtils.YMDHMS) + companyName + RandomUtil.randomNumbers(4) ;
        supplierOssPath.setZipPath(fileName+".zip");
        supplierOssPath.setCompanyName(companyName);
        supplierOssPath.setPassword(pwd);

        List<String> childFilePath = new ArrayList<>();
        for(int i=0;i<lists.size();i++){
            int num = i+1;
            String tempZip = fileName+"("+num+"-"+lists.size()+").zip";
            String zipFilePath = CollectionConstants.TMP_SUPPLIER_FOLDER_OSS + "/" + tempZip;
            List<String> files = new ArrayList<>();
            lists.get(i).stream().forEach(supMaterialInfo -> {

                String filePath = CollectionConstants.TMP_SUPPLIER_FOLDER_OSS+"/"+supMaterialInfo.getFileName()+getSuffix(supMaterialInfo.getOssUrl());
                files.add(filePath);
            });
            Zip4jUtil.zipFilesWithPassword(files, zipFilePath, pwd);
            childFilePath.add(zipFilePath);
        }
        supplierOssPath.setChildFilePath(childFilePath);

        supplierOssPathMap.put(supplierCode,supplierOssPath);
    }

    public String getSuffix(String ossUrl){
        int num = ossUrl.lastIndexOf(".");
        String suffix = null;
        if(num==-1){
            suffix=".jpeg";
        }else{
            suffix=ossUrl.substring(num);
        }
        return suffix;
    }

    public void uploadOssSftp(String supplierCode,SupplierOssPath supplierOssPath)throws Exception{
        PlcOutSourceCompanyExample example = new PlcOutSourceCompanyExample();
        example.createCriteria().andCompanyCodeEqualTo(supplierCode);
        List<PlcOutSourceCompany> plcOutSourceCompanies = plcOutSourceCompanyMapper.selectByExample(example);

        SftpServer sftpServer = SftpServer.builder()
                .host(plcOutSourceCompanies.get(0).getSftpHost())
                .port(Integer.parseInt(plcOutSourceCompanies.get(0).getSftpPort()))
                .username(plcOutSourceCompanies.get(0).getSftpAccount())
                .password(plcOutSourceCompanies.get(0).getSftpPassword())
                .build();
        SFTPUtil sftp = new SFTPUtil(sftpServer);
        try {
            sftp.login();
            for(int i=0;i<supplierOssPath.getChildFilePath().size();i++){
                InputStream zipInput = new FileInputStream(supplierOssPath.getChildFilePath().get(i));
                File file = new File(supplierOssPath.getChildFilePath().get(i));
                sftp.upload(plcOutSourceCompanies.get(0).getSftpPath(), file.getName(), zipInput);
            }
        } finally {
            sftp.logout();
        }

        //发邮件
        SendEmalMsgReq sendEmalMsgReq = new SendEmalMsgReq();
        sendEmalMsgReq.setEmail(plcOutSourceCompanies.get(0).getContactEmail());
        sendEmalMsgReq.setTrigger(EMAIL_TRIGGER);
        sendEmalMsgReq.setUid(DEFAULT_ID);
        sendEmalMsgReq.setSupplierName(plcOutSourceCompanies.get(0).getCompanyName());
        sendEmalMsgReq.setZipName(supplierOssPath.getZipPath());
        sendEmalMsgReq.setPassword(supplierOssPath.getPassword());

        rabbitTemplate.convertAndSend(EMAIL_EXCHANGE, null, JSON.toJSONString(sendEmalMsgReq));
    }

    /**
     * 修改下载成功的文件
     * @param batchNo
     * @param supplierCode
     * @param status
     * @param msg
     */
    public void updateMaterialInfo(String batchNo,String supplierCode,int status,String msg){
        //更新记录
        SupMaterialInfo  supMaterialInfo = new SupMaterialInfo();
        supMaterialInfo.setStatus(status);
        supMaterialInfo.setRemark(msg);
        SupMaterialInfoExample example = new SupMaterialInfoExample();
        example.createCriteria().andBatchNoEqualTo(batchNo).andSupperCodeEqualTo(supplierCode).andStatusEqualTo(4);
        supMaterialInfoMapper.updateByExampleSelective(supMaterialInfo,example);
    }


}
