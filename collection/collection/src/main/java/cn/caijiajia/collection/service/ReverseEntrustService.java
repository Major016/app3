package cn.caijiajia.collection.service;

import cn.caijiajia.collection.ares.domain.*;
import cn.caijiajia.collection.ares.mapper.PlcCommonJobStatusChildMapper;
import cn.caijiajia.collection.ares.mapper.PlcCommonJobStatusMapper;
import cn.caijiajia.collection.ares.mapper.PlcOutSourceCompanyMapper;
import cn.caijiajia.collection.bo.sftp.SftpServer;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.constant.JobStatus;
import cn.caijiajia.collection.common.constant.JobTypes;
import cn.caijiajia.collection.datahub.domain.AdsAppCollectPushFanweituoCustomerInfoDf;
import cn.caijiajia.collection.datahub.domain.AdsAppCollectPushFanweituoOrderInfoDf;
import cn.caijiajia.collection.datahub.domain.AdsAppCollectPushFanweituoResultDfExample;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectPushFanweituoCustomerInfoDfMapper;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectPushFanweituoOrderInfoDfMapper;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectPushFanweituoResultDfMapper;
import cn.caijiajia.collection.dto.SendEmalMsgReq;
import cn.caijiajia.collection.dto.SupplierOssPath;
import cn.caijiajia.collection.service.ares.PlcCommonJobStatusChildService;
import cn.caijiajia.collection.service.ares.PlcCommonJobStatusService;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.SFTPUtil;
import cn.caijiajia.collection.util.Zip4jUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.fastjson.JSON;
import com.csvreader.CsvWriter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class ReverseEntrustService {


    @Autowired
    private PlcCommonJobStatusMapper plcCommonJobStatusMapper;
    @Autowired
    private PlcCommonJobStatusChildMapper plcCommonJobStatusChildMapper;

    @Autowired
    private AdsAppCollectPushFanweituoResultDfMapper adsAppCollectPushFanweituoResultDfMapper;
    @Autowired
    private AdsAppCollectPushFanweituoCustomerInfoDfMapper adsAppCollectPushFanweituoCustomerInfoDfMapper;

    @Autowired
    private AdsAppCollectPushFanweituoOrderInfoDfMapper adsAppCollectPushFanweituoOrderInfoDfMapper;

    @Autowired
    private PlcOutSourceCompanyMapper plcOutSourceCompanyMapper;

    @Autowired
    private SupplierDpService supplierDpService;

    @Autowired
    private PlcCommonJobStatusChildService plcCommonJobStatusChildService;

    @Autowired
    private PlcCommonJobStatusService plcCommonJobStatusService;

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    private static final String[] customerInfoHead={"用户标识","客户号","客户姓名","手机号","紧急联系人姓名","紧急联系人号码",
            "一般联系人姓名","一般联系人号码","身份证号","逾期笔数","首次借款时间","最大逾期天数","贷款总金额","逾期及未来金额",
            "逾期金额","当前逾期状态","身份证地址","放款本金","未到期金额","逾期本金","客户类型","公司名字","公司代码"};

    private static final String[] orderInfoHead={"用户标识","客户号","订单号","贷款总金额","逾期及未来金额","订单状态",
            "逾期金额","放款本金","剩余本金","剩余利息","剩余滞纳金（违约金）","剩余罚息（逾期利息）","初始期数","起息日",
            "逾期天数","资方","剩余担保费","未到期金额","逾期本金","订单类型","公司名字","公司代码"};

    private static final String pwdCode="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789~!@#$%^-+";

    private final static String DEFAULT_ID = "0000-0000-0000-0000";

    private final static String EMAIL_TRIGGER="FANWEITUO_SEND_FILE";

    private final static String EMAIL_EXCHANGE="collection.exechange.fanweituoSendFile";

    public boolean preHandle(String batchNo){
        PlcCommonJobStatusExample commonJobStatusExample = new PlcCommonJobStatusExample();
        commonJobStatusExample.createCriteria().andBusinessNoEqualTo(batchNo).andJobNameEqualTo(JobTypes.REVERSE_ENTRUST_JOB.name());
        List<PlcCommonJobStatus> commonJobStatuses = plcCommonJobStatusMapper.selectByExample(commonJobStatusExample);

        if (CollectionUtils.isNotEmpty(commonJobStatuses) &&
                StringUtils.equalsAny(commonJobStatuses.get(0).getStatus(), JobStatus.SUCCESS.name(), JobStatus.RUNNING.name())) {
            log.info("反委托正在执行或已完成");
            return false;
        }
        AdsAppCollectPushFanweituoResultDfExample fanweituoResultDfExample = new AdsAppCollectPushFanweituoResultDfExample();
        fanweituoResultDfExample.createCriteria().andBatchNoEqualTo(batchNo);
        int countByExample = adsAppCollectPushFanweituoResultDfMapper.countByExample(fanweituoResultDfExample);
        if (countByExample > 0) {
            return true;
        }else {
            log.info("反委托上游数据未准备好");
            return false;
        }
    }


    public void execute(String batchNo){
        PlcCommonJobStatusExample commonJobStatusExample = new PlcCommonJobStatusExample();
        commonJobStatusExample.createCriteria().andBusinessNoEqualTo(batchNo).andJobNameEqualTo(JobTypes.REVERSE_ENTRUST_JOB.name());
        List<PlcCommonJobStatus> commonJobStatuses = plcCommonJobStatusMapper.selectByExample(commonJobStatusExample);
        //供应商
        List<String> supNamCod;
        if (CollectionUtils.isEmpty(commonJobStatuses)) {
            //新增PlcCommonJobStatus
            plcCommonJobStatusService.insert(JobTypes.REVERSE_ENTRUST_JOB.name(), "", batchNo, JobStatus.RUNNING.name());
            supNamCod = adsAppCollectPushFanweituoCustomerInfoDfMapper.selectSupNamCod(batchNo);
        }else {
            //修改PlcCommonJobStatus
            plcCommonJobStatusMapper.updateStatusByJobTypeAndBusinessNo(JobStatus.RUNNING.name(), JobTypes.REVERSE_ENTRUST_JOB.name(), batchNo);
            PlcCommonJobStatusChildExample jobChildExample = new PlcCommonJobStatusChildExample();
            jobChildExample.createCriteria().andBusinessNoEqualTo(batchNo).
                    andJobNameEqualTo(JobTypes.REVERSE_ENTRUST_JOB.name()).
                    andStatusEqualTo(JobStatus.FAIL.name());
            List<PlcCommonJobStatusChild> children = plcCommonJobStatusChildMapper.selectByExample(jobChildExample);
            supNamCod = children.stream().map(PlcCommonJobStatusChild::getBusinessName).collect(Collectors.toList());
        }
        Map<String, SupplierOssPath> supplierOssPathMap =new HashMap<>();
        supNamCod.forEach(v -> handle(v, batchNo, supplierOssPathMap));
        supplierOssPathMap.forEach((key,value)->{
            try{
                uploadOssSftp(key,value);
                plcCommonJobStatusChildMapper.updateStatusByBusinessNoAndBusinessName(JobStatus.SUCCESS, batchNo ,key);
            }catch (Exception e){
                log.error("{}:sftp文件上传失败,error",key,e);
                plcCommonJobStatusChildMapper.updateStatusByBusinessNoAndBusinessName(JobStatus.FAIL, batchNo ,key);
            }
        });
        //删除文件
        supplierDpService.cleanDir(CollectionConstants.TMP_FANWEITUO);
        postHandle(batchNo);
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
            InputStream zipInput = new FileInputStream(supplierOssPath.getZipPath());
            File file = new File(supplierOssPath.getZipPath());
            sftp.upload(plcOutSourceCompanies.get(0).getSftpPath(), file.getName(), zipInput);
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

    public void handle(String supNamCod, String batchNo, Map<String, SupplierOssPath> supplierOssPathMap){
        try {
            plcCommonJobStatusChildService.insertOrUpdate(batchNo,supNamCod, JobTypes.REVERSE_ENTRUST_JOB.name(), JobStatus.RUNNING.name());
            PlcOutSourceCompanyExample companyExample = new PlcOutSourceCompanyExample();
            companyExample.createCriteria().andCompanyCodeEqualTo(supNamCod);
            List<PlcOutSourceCompany> sourceCompanies = plcOutSourceCompanyMapper.selectByExample(companyExample);
            if (CollectionUtils.isEmpty(sourceCompanies)) {
                plcCommonJobStatusChildMapper.updateStatusByBusinessNoAndBusinessName(JobStatus.FAIL, batchNo ,supNamCod);
                log.error("没有查到供应商信息", supNamCod);
                return;
            }
            PlcOutSourceCompany outSourceCompany = sourceCompanies.get(0);
            //创建目录
            supplierDpService.checkMkdir(CollectionConstants.TMP_FANWEITUO);
            //生成csv文件
            List<AdsAppCollectPushFanweituoCustomerInfoDf> customerInfoDfs = adsAppCollectPushFanweituoCustomerInfoDfMapper.selectByBatchNoAndSupNamCod(batchNo, supNamCod);
            String cusFilePath = createdCsv(customerInfoHead, customerInfoDfs, "反委托客户明细", outSourceCompany.getCompanyName(), 23);
            List<AdsAppCollectPushFanweituoOrderInfoDf> orderInfoDfs = adsAppCollectPushFanweituoOrderInfoDfMapper.selectByBatchNoAndSupNamCod(batchNo, supNamCod);
            log.info("反委托客户数量:{} ,订单数量:{}, company:{}", customerInfoDfs.size(), orderInfoDfs.size(), supNamCod);
            String orderFilePath = createdCsv(orderInfoHead, orderInfoDfs, "反委托订单明细", outSourceCompany.getCompanyName(), 21);
            //打包
            String pwd = RandomUtil.randomString(pwdCode, 10);
            log.info("pwd:{}, company:{}", pwd, supNamCod);
            String zipFile = createFileZip(outSourceCompany.getCompanyName(), cusFilePath, orderFilePath, pwd);
            SupplierOssPath supplierOssPath = new SupplierOssPath();
            supplierOssPath.setZipPath(zipFile);
            supplierOssPath.setCompanyName(outSourceCompany.getCompanyName());
            supplierOssPath.setPassword(pwd);
            supplierOssPath.setChildFilePath(Lists.newArrayList(zipFile));
            supplierOssPathMap.put(supNamCod, supplierOssPath);
            log.info("反委托打包完成：{}", supNamCod);
        }catch (Exception e){
            plcCommonJobStatusChildService.insertOrUpdate(batchNo, supNamCod, JobTypes.REVERSE_ENTRUST_JOB.name(), JobStatus.FAIL.name());
            log.error("反委托打包失败", e);
        }
    }


    private String createdCsv(String[] head, List data, String fileNamePre, String companyName, int count) {
        //反委托订单明细{年月日时分秒}{委外厂商简称}{随机数}.csv
        String fileName = fileNamePre+ DateUtils.convert2Str(new Date(),DateUtils.YMDHMS) + companyName + RandomUtil.randomNumbers(4)+".csv";
        File dataFile = null;
        CsvWriter csvWriter = null;
        try{
            dataFile = new File(CollectionConstants.TMP_FANWEITUO+ File.separator +fileName);
            csvWriter = new CsvWriter(dataFile.getCanonicalPath(), ',', Charset.forName("GBK"));
            csvWriter.writeRecord(head);
            for(int i=0;i<data.size();i++){
                Object obj = data.get(i);
                String row[] = getRowDate(obj, count);
                csvWriter.writeRecord(row);
            }
            return dataFile.getCanonicalPath();
        }catch (Exception e){
            throw new CjjClientException(1,"生成csv文件失败：{}"+fileName, e);
        }finally {
            if (csvWriter != null) {
                csvWriter.close();
            }
        }
    }

    private String[] getRowDate(Object obj, int count) {
        if(count == 23){
            AdsAppCollectPushFanweituoCustomerInfoDf customerInfoDf = (AdsAppCollectPushFanweituoCustomerInfoDf) obj;
            String[] record = {customerInfoDf.getUid(), customerInfoDf.getCustomerNo(), customerInfoDf.getName(), customerInfoDf.getRegMob(), customerInfoDf.getCloseName(),
                    customerInfoDf.getCloseMobile(), customerInfoDf.getCommonName(), customerInfoDf.getCommonMobile(),customerInfoDf.getIdtNo(),
                    String.valueOf(customerInfoDf.getOvdNum()), customerInfoDf.getFstItsDte(), String.valueOf(customerInfoDf.getMaxOvdDay()),
                    toStr(customerInfoDf.getTotalAmount()), toStr(customerInfoDf.getUnpaidTotalAmount()), toStr(customerInfoDf.getOvdAmount()),
                    customerInfoDf.getCurrentOverdueStatus(),customerInfoDf.getIdentAddress(), toStr(customerInfoDf.getTotalPrincipal()),
                    toStr(customerInfoDf.getWaitUnpaidAmount()), toStr(customerInfoDf.getOvdPrincipal()), customerInfoDf.getCustomerType(),
                    customerInfoDf.getSupNamRel(), customerInfoDf.getSupNamCod()};
            return record;
        }else {
            AdsAppCollectPushFanweituoOrderInfoDf orderInfoDf = (AdsAppCollectPushFanweituoOrderInfoDf) obj;
            String[] record = {orderInfoDf.getUid(), orderInfoDf.getCustomerNo(), orderInfoDf.getOrderNo(), toStr(orderInfoDf.getTotalAmount()),
                    toStr(orderInfoDf.getUnpaidTotalAmount()), orderInfoDf.getCurrentOverdueStatus(), toStr(orderInfoDf.getOvdAmount()),
                    toStr(orderInfoDf.getTotalPrincipal()), toStr(orderInfoDf.getLftRepPrc()), toStr(orderInfoDf.getLftRepFee()),
                    toStr(orderInfoDf.getUnpaidLateFee()), toStr(orderInfoDf.getUnpaidPenaltyInterest()), String.valueOf(orderInfoDf.getStgNum()),
                    orderInfoDf.getFstItsDte(), String.valueOf(orderInfoDf.getOvdDay()), orderInfoDf.getBnkNam(), toStr(orderInfoDf.getUnpaidGuranteeAmount()),
                    toStr(orderInfoDf.getWaitUnpaidAmount()), toStr(orderInfoDf.getOvdPrincipal()), orderInfoDf.getOrderType(), orderInfoDf.getSupNamRel(),
                    orderInfoDf.getSupNamCod()};
            return record;
        }
    }

    private String toStr(BigDecimal bigDecimal){
        if (Objects.isNull(bigDecimal)) {
            return "";
        }else {
            return bigDecimal.toString();
        }
    }


    public String createFileZip(String companyName, String cusInfoFilePath, String orderInfoFilePath, String pwd){
        //反委托订单明细{年月日时分秒}{委外厂商简称}{随机数}.zip
        String fileName = "反委托订单明细" + DateUtils.convert2Str(new Date(), DateUtils.YMDHMS) + companyName + RandomUtil.randomNumbers(4) + ".zip";
        String zipFilePath = CollectionConstants.TMP_FANWEITUO + "/" + fileName;
        List<String> list = new ArrayList<>();
        if(org.springframework.util.StringUtils.isEmpty(cusInfoFilePath)){
            throw new CjjClientException(1,"资产处置委案明细文件缺失" + cusInfoFilePath);
        }
        if(org.springframework.util.StringUtils.isEmpty(orderInfoFilePath)){
            throw new CjjClientException(1,"订单还款详情明细文件缺失" + orderInfoFilePath);
        }
        list.add(cusInfoFilePath);
        list.add(orderInfoFilePath);
        Zip4jUtil.zipFilesWithPassword(list, zipFilePath, pwd);
        return zipFilePath;
    }

    public void postHandle(String batchNo){
        List<String> supNamCods = adsAppCollectPushFanweituoCustomerInfoDfMapper.selectSupNamCod(batchNo);
        PlcCommonJobStatusChildExample statusChildExample = new PlcCommonJobStatusChildExample();
        statusChildExample.createCriteria().
                andBusinessNoEqualTo(batchNo).
                andJobNameEqualTo(JobTypes.REVERSE_ENTRUST_JOB.name()).
                andStatusEqualTo(JobStatus.SUCCESS.name());
        int countByExample = plcCommonJobStatusChildMapper.countByExample(statusChildExample);

        if(CollectionUtils.isNotEmpty(supNamCods) && supNamCods.size() == countByExample){
            plcCommonJobStatusMapper.updateStatusByJobTypeAndBusinessNo(JobStatus.SUCCESS.name(), JobTypes.REVERSE_ENTRUST_JOB.name(), batchNo);
        }else {
            plcCommonJobStatusMapper.updateStatusByJobTypeAndBusinessNo(JobStatus.FAIL.name(), JobTypes.REVERSE_ENTRUST_JOB.name(), batchNo);
        }
    }
}
