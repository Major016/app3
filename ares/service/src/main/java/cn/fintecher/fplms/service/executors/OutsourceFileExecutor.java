package cn.fintecher.fplms.service.executors;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.fintecher.fplms.common.constant.AresContstant;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.OutSourceFileStatus;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.OutSourceCompany;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.model.SftpServer;
import cn.fintecher.fplms.service.model.request.OutSourceBatchRecordRequest;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.SftpService;
import cn.fintecher.fplms.service.utils.FileUtils;
import cn.fintecher.fplms.service.utils.PriceFormatUtils;
import cn.fintecher.fplms.service.utils.Zip4jUtil;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.beanutils.PropertyUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The type Outsource file executor.
 */
@Service
@Slf4j
public class OutsourceFileExecutor {
    private static final String TMP_WEIWAI_FOLDER = "/tmp/weiwai";
    @Autowired
    private OutSourceBatchRecordRepository batchRecordRepository;
    @Autowired
    private OutSourceCompanyRepository outSourceCompanyRepository;
    @Autowired
    private Configs configs;
    @Autowired
    private PlcOutSourceFtpCustomerInfoRepository plcOutSourceFtpCustomerInfoRepository;
    @Autowired
    private PlcOutSourceFtpOrderInfoRepository plcOutSourceFtpOrderInfoRepository;
    @Autowired
    private OssService ossService;
    @Autowired
    private SftpService sftpService;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private LoanInfoRepository loanInfoRepository;
    @Autowired
    private PersonalContactRepository personalContactRepository;
    @Autowired
    private UserTagRepository userTagRepository;
    @Autowired
    private SwitchConfigs switchConfigs;

    /**
     * Execute.
     *
     * @param outSourceBatchRecordRequests the out source batch record requests
     */
    public void execute(List<OutSourceBatchRecordRequest> outSourceBatchRecordRequests){
        for (OutSourceBatchRecordRequest outSourceBatchRecordRequest:outSourceBatchRecordRequests) {
            this.execute(outSourceBatchRecordRequest);
        }

    }

    /**
     * Execute.
     *
     * @param param the param
     */
    public void execute(OutSourceBatchRecordRequest param) {
        //针对每个批次的客户进行生成客户文件及订单文件
        try {
            List<PlcOutsourceFtpCustomerInfo> outSourceCustomers;
            Long companyId = param.getCompanyId();
            Optional<OutSourceCompany> companyOptional = outSourceCompanyRepository.findById(companyId);
            //判断是否公司是否存在或公司是否有效公司是否开通ftp
            if(!companyOptional.isPresent() || (companyOptional.isPresent() &&((companyOptional.get().getArchive().compareTo(0) > 0 ) || (companyOptional.get().getSftpHost() == null)))){
                // 更新委外批次任务失败原因
                batchRecordRepository.updateByBatchNo(param.getBatchNo(),null,"FAILURE","委外公司"+param.getCompanyName()+"配置不可用");
                return;
            }
            batchRecordRepository.updateByBatchNo(param.getBatchNo(),null, OutSourceFileStatus.BUILDING.getValue(),null);
            //对应设置委外公司字段
            //客户文件
            String caseFile = companyOptional.get().getCaseFile();
            String orderFile = companyOptional.get().getOrderFile();
            String[] caseFileField = caseFile.split(",");
            String[] orderFileField = orderFile.split(",");
            ArrayList< String> custList = new ArrayList<String>(caseFileField.length);
            CollectionUtils.addAll(custList,caseFileField);
            ArrayList< String> orderList = new ArrayList<String>(orderFileField.length);
            CollectionUtils.addAll(orderList,orderFileField);

            LinkedHashMap<String, String> linkedCusColMap = Maps.newLinkedHashMap();
            LinkedHashMap<String, String> outsourceHandCountCustField = configs.getAresOutsourceHandCountCustField();
            LinkedHashMap<String, String> linkedOrderColMap = Maps.newLinkedHashMap();
            LinkedHashMap<String, String> outsourceHandCountOrderField = configs.getAresOutsourceHandCountOrderField();
            for (Map.Entry<String, String> entry : outsourceHandCountCustField.entrySet()) {
                if (!custList.contains(entry.getKey())) {
                    continue;
                }
                String[] split = entry.getValue().split("-");
                linkedCusColMap.put(split[0], split[1]);
            }
            for (Map.Entry<String, String> entry : outsourceHandCountOrderField.entrySet()) {
                if (!orderList.contains(entry.getKey())) {
                    continue;
                }
                String[] split = entry.getValue().split("-");
                linkedOrderColMap.put(split[0], split[1]);
            }
            Long id = 0l;
            StringBuilder custSb = new StringBuilder();
            //文件header标题
            for (Map.Entry<String, String> entry : linkedCusColMap.entrySet()) {
                custSb.append(entry.getValue());
                custSb.append(",");
            }
            //特殊用户列
            custSb.append("是否包含特殊订单");
            custSb.append("\r\n");
            StringBuilder orderSb = new StringBuilder();
            //文件header标题
            for (Map.Entry<String, String> entry : linkedOrderColMap.entrySet()) {
                orderSb.append(entry.getValue());
                orderSb.append(",");
            }
            orderSb.append("数据标签");
            orderSb.append("\r\n");
            //定义金额转换字段
            List<String> amountField = Lists.newArrayList("creditLimit","amount", "allExceedAmount", "exceedAmount", "principal","overDuePrin","interest","overDueLateFee","overDueInt","guaranteeFee","unpaidAmount","exceedPrincipal");
            while (CollectionUtils.isNotEmpty(outSourceCustomers = getCustomerInfoListLimit(param.getBatchNo(), id))){
                for (PlcOutsourceFtpCustomerInfo outSourceCustomer : outSourceCustomers) {
                    CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(outSourceCustomer.getCustomerNo());
                    // 处理客户是否易诉
                    this.dealCustomerComplaint(outSourceCustomer, caseInfo.getId());
                    for (Map.Entry<String, String> entry : linkedCusColMap.entrySet()) {
                        String append = "";
                        Field declaredField = PlcOutsourceFtpCustomerInfo.class.getDeclaredField(entry.getKey());
                        Class<?> type = declaredField.getType();
                        if (type == Date.class) {
                            Date objVal = (Date) PropertyUtils.getProperty(outSourceCustomer, entry.getKey());
                            if (objVal != null) {
                                SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                append = format.format(objVal);
                            }
                        } else if (amountField.contains(entry.getKey())
                                && type == Integer.class) {
                            Integer objVal = (Integer) PropertyUtils.getProperty(outSourceCustomer, entry.getKey());
                            if (objVal != null) {
                                append = PriceFormatUtils.getStringFormatValue(objVal, true);
                            }
                        } else {
                            append = BeanUtils.getProperty(outSourceCustomer, entry.getKey());
                        }

                        custSb.append(StringUtils.isBlank(append) || "null".equals(append) ? "" : append);
                        custSb.append(",");
                    }
                    //处理客户特殊订单标识
                    List<String> list = Arrays.asList("C", "D", "E");
                    if(caseInfo !=null){
                        if(list.contains(caseInfo.getOrderType())){
                            custSb.append("Y");
                        }
                        if("F".equalsIgnoreCase(caseInfo.getOrderType())){
                            custSb.append("N");
                        }
                    }
                    custSb.append(",");
                    custSb.deleteCharAt(custSb.lastIndexOf(","));
                    custSb.append("\r\n");
                }
                //处理订单文件
                handleOrderFileData(orderSb,outSourceCustomers,linkedOrderColMap);
                id = outSourceCustomers.get(outSourceCustomers.size() - 1).getId();
            }
            OutSourceCompany outSourceCompany = companyOptional.get();
            OutSourceBatchRecord outSourceBatchRecord = batchRecordRepository.findByBatchNo(param.getBatchNo());
            customerFileUpload(custSb,outSourceCompany,param,outSourceBatchRecord);
            orderFileUpload(orderSb,outSourceCompany, param,outSourceBatchRecord);
            batchRecordRepository.updateByBatchNo(param.getBatchNo(),new Date() ,OutSourceFileStatus.SUCCESS.getValue(),null);
        } catch (Exception e) {
            log.warn("委外发生异常", e);
            batchRecordRepository.updateByBatchNo(param.getBatchNo(),null, OutSourceFileStatus.FAILURE.getValue(),e.getMessage());
        }
    }

    /**
     * 处理客户是否易投诉
     */
    private void dealCustomerComplaint(PlcOutsourceFtpCustomerInfo outSourceCustomer, Long caseId) {
        int count = userTagRepository.countByCaseIdAndTagCode(caseId, AresContstant.CUSTOMER_COMPLAINT_TAG_CODE);
        outSourceCustomer.setComplaint(count > 0 ? CommonFlag.YES.getDesc() : CommonFlag.NO.getDesc());
    }

    private void orderFileUpload(StringBuilder orderSb,OutSourceCompany outSourceCompany,OutSourceBatchRecordRequest param,OutSourceBatchRecord outSourceBatchRecord) {
        String cvsStr = orderSb.toString();
        String fileBaseName = param.getBatchNo() + "_" + outSourceCompany.getCompanyName() + outSourceBatchRecord.getTenantCode() +"_order" ;
        String fileName = fileBaseName + ".csv";

//        try (InputStream inputStream = new ByteArrayInputStream(cvsStr.getBytes())) {
//            // （批次号前8位或委案日期）日期_外包公司名称_手別
//            String folderName = configs.getOutsourceFolderName();
//            String outsourceBucketName = configs.getOutsourceBucketName();
//            Preconditions.checkState(ossService.uploadFile(outsourceBucketName, folderName, fileName, inputStream, null), "上传订单文件到s3失败；文件名 = %d, s3目录 = %d", fileName, folderName);
//        } catch (Exception e) {
//            log.warn("上传订单文件至s3发生异常", e);
//        }
        SftpServer sftpServer = SftpServer.builder()
                .host(outSourceCompany.getSftpHost())
                .port(Integer.valueOf(outSourceCompany.getSftpPort()))
                .username(outSourceCompany.getSftpAccount())
                .password(outSourceCompany.getSftpPassword())
                .build();
        String zipFileName = fileBaseName + ".zip";
        String csvFilePath = TMP_WEIWAI_FOLDER + "/" + fileName;
        String zipFilePath = TMP_WEIWAI_FOLDER + "/" + zipFileName;
        List<String> weiwaiEncodeAccounts = configs.getWeiwaiEncodeAccounts();

        try {
            if(configs.isWeiwaiEncodeOpening() || weiwaiEncodeAccounts.contains(outSourceCompany.getSftpAccount())){
                FileUtils.writeStringToFile(csvFilePath,cvsStr);
                String weiwaiEncodeRules = configs.getWeiwaiEncodeRules()+outSourceCompany.getSftpAccount();
                Zip4jUtil.zipFileWithPassword(csvFilePath,zipFilePath,weiwaiEncodeRules);
                InputStream zipInput = new FileInputStream(zipFilePath);
                log.info("委外客户订单文件加密完成:{}",zipFilePath);

                Preconditions.checkState(sftpService.uploadForIs(sftpServer, zipInput, outSourceCompany.getSftpPath(), zipFileName), "上传订单文件至sftp失败");
            }else {
                Preconditions.checkState(sftpService.uploadForByte(sftpServer, cvsStr.getBytes(), outSourceCompany.getSftpPath(), fileName), "上传订单文件至sftp失败");
            }
        } catch (Exception e) {
            log.warn("上传订单文件至sftp发生异常", e);
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("batchNo",fileBaseName);
            jsonMap.put("number",1);
            MetricsLogger.logJson(Constant.ARES_OUT_SOURCE_SFTP_KEY, jsonMap);

        }finally {
            FileUtils.deleteFile(csvFilePath);
            FileUtils.deleteFile(zipFilePath);
        }
    }

    private void customerFileUpload(StringBuilder custSb,OutSourceCompany outSourceCompany, OutSourceBatchRecordRequest param,OutSourceBatchRecord outSourceBatchRecord) {
        String custContent = String.valueOf(custSb);
        if (StringUtils.isNotBlank(custContent)) {
            String fileBaseName = param.getBatchNo() + "_" + param.getCompanyName()+ outSourceBatchRecord.getTenantCode() ;
            String fileName = fileBaseName + ".csv";

//            try (InputStream inputStream = new ByteArrayInputStream(custContent.getBytes())) {
//                // （批次号前8位或委案日期）日期_外包公司名称_手別
//                String folderName = configs.getOutsourceFolderName();
//                String outsourceBucketName = configs.getOutsourceBucketName();
//                Preconditions.checkState(ossService.uploadFile(outsourceBucketName, folderName, fileName, inputStream, null), "上传文件到s3失败；文件名 = %s, s3目录 = %s", fileName, folderName);
//            } catch (Exception e) {
//                log.warn("上传文件至s3发生异常", e);
//            }
            SftpServer sftpServer = SftpServer.builder()
                    .host(outSourceCompany.getSftpHost())
                    .port(Integer.valueOf(outSourceCompany.getSftpPort()))
                    .username(outSourceCompany.getSftpAccount())
                    .password(outSourceCompany.getSftpPassword())
                    .build();
            List<String> weiwaiEncodeAccounts = configs.getWeiwaiEncodeAccounts();
            String zipFileName = fileBaseName + ".zip";

            // 创建临时文件夹存放中间文件
            File folder = new File(TMP_WEIWAI_FOLDER);
            if (!folder.exists()) {
                try {
                    folder.mkdirs();
                } catch (Exception e) {
                    throw new CjjServerException(e);
                }
            }

            String csvFilePath = TMP_WEIWAI_FOLDER + "/" + fileName;
            String zipFilePath = TMP_WEIWAI_FOLDER + "/" + zipFileName;

            try {
                if (configs.isWeiwaiEncodeOpening() || weiwaiEncodeAccounts.contains(outSourceCompany.getSftpAccount())) {
                    FileUtils.writeStringToFile(csvFilePath, custContent);
                    String weiwaiEncodeRules = configs.getWeiwaiEncodeRules() + outSourceCompany.getSftpAccount();
                    Zip4jUtil.zipFileWithPassword(csvFilePath, zipFilePath, weiwaiEncodeRules);
                    InputStream zipInput = new FileInputStream(zipFilePath);
                    log.info("委外客户文件加密完成:{}", zipFilePath);
                    Preconditions.checkState(sftpService.uploadForIs(sftpServer, zipInput, outSourceCompany.getSftpPath(), zipFileName), "上传文件至sftp失败");
                } else {
                    Preconditions.checkState(sftpService.uploadForByte(sftpServer, custContent.getBytes(), outSourceCompany.getSftpPath(), fileName), "上传订单文件至sftp失败");
                }
            } catch (Exception e) {
                log.warn("上传文件至sftp发生异常", e);

                Map<String, Object> jsonMap = new HashMap<>();
                jsonMap.put("batchNo",fileBaseName);
                jsonMap.put("number",1);
                MetricsLogger.logJson(Constant.ARES_OUT_SOURCE_SFTP_KEY, jsonMap);

                throw new CjjClientException(500, "上传文件至sftp失败");
            } finally {
                FileUtils.deleteFile(csvFilePath);
                FileUtils.deleteFile(zipFilePath);
            }
        }
    }

    private void handleOrderFileData(StringBuilder orderCsv, List<PlcOutsourceFtpCustomerInfo> outSourceCustomerInfoList, LinkedHashMap<String, String> outsourceOrderField) throws Exception{
        //遍历用户，查询每个用户名下需要推送的订单
        List<String> amountField = Lists.newArrayList("amount", "allExceedAmount", "exceedAmount", "principal","overDuePrin","interest","overDueLateFee","overDueInt","guaranteeFee","unpaidAmount","exceedPrincipal","amcFee");
        List<String> bankField = Lists.newArrayList("loanListBank");
        HashMap<String, String> aresOutsourceOrderTagMapping = configs.getAresOutsourceOrderTagMapping();
        for (PlcOutsourceFtpCustomerInfo customerInfo : outSourceCustomerInfoList) {
            List<PlcOutsourceFtpOrderInfo> orderInfoList = plcOutSourceFtpOrderInfoRepository.queryOrderByCusNo(customerInfo.getBatchNo(),customerInfo.getCustomerNo());
            for (PlcOutsourceFtpOrderInfo outSourceOrderInfo : orderInfoList) {
                for (Map.Entry<String, String> entry : outsourceOrderField.entrySet()) {
                    String append = "";
                    Field declaredField = PlcOutsourceFtpOrderInfo.class.getDeclaredField(entry.getKey());
                    Class<?> type = declaredField.getType();
                    if (type == Date.class) {
                        Date objVal = (Date) PropertyUtils.getProperty(outSourceOrderInfo, entry.getKey());
                        if (objVal != null) {
                            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            append = format.format(objVal);
                        }
                    } else if (amountField.contains(entry.getKey())
                            && type == Integer.class) {
                        Integer objVal = (Integer) PropertyUtils.getProperty(outSourceOrderInfo, entry.getKey());
                        if (objVal != null) {
                            append = PriceFormatUtils.getStringFormatValue(objVal, true);
                        }
                    } else if (bankField.contains(entry.getKey())) {
                        String objVal = (String) PropertyUtils.getProperty(outSourceOrderInfo, entry.getKey());
                        if (StringUtils.isNotBlank(objVal)) {
                            append = BankEnum.valueOf(objVal).getBankName();
                        }
                    }else {
                        append = BeanUtils.getProperty(outSourceOrderInfo, entry.getKey());
                    }

                    orderCsv.append(StringUtils.isBlank(append) || "null".equals(append) ? "" : append);
                    orderCsv.append(",");
                }
                List<LoanInfo> loanInfos = loanInfoRepository.findByLoanNo(outSourceOrderInfo.getOrderNo());
                if(CollectionUtils.isNotEmpty(loanInfos)){
                    LoanInfo loanInfo = loanInfos.get(0);
                    orderCsv.append(aresOutsourceOrderTagMapping.get(loanInfo.getDataTag()));
                }
                orderCsv.append(",");
                orderCsv.deleteCharAt(orderCsv.lastIndexOf(","));
                orderCsv.append("\r\n");
            }

        }
    }

    /**
     * Get customer info list limit list.
     *
     * @param batchNo the batch no
     * @param id      the id
     * @return the list
     */
    public List<PlcOutsourceFtpCustomerInfo> getCustomerInfoListLimit(String batchNo, Long id){
        //按500条处理
        List<PlcOutsourceFtpCustomerInfo> outSourceCustomers = plcOutSourceFtpCustomerInfoRepository.queryOutSourceCustomer(batchNo, id);
        // 查询客户号码停催记录,将停催字段置为空
        if (Objects.equals(switchConfigs.getAresOutFilePhoneHide(), 1)) {
            this.dealStopCollectionPhone(outSourceCustomers);
        }
        return outSourceCustomers;
    }

    /**
     * 判断是否要清空处于停催状态的号码字段
     */
    private void dealStopCollectionPhone(List<PlcOutsourceFtpCustomerInfo> outSourceCustomers) {
        List<String> caseNumberList = new ArrayList<>();
        List<String> phoneList = new ArrayList<>();
        outSourceCustomers.forEach(c -> {
            caseNumberList.add(c.getCustomerNo());
            if(StringUtils.isNotBlank(c.getCloseMobile())) {
                phoneList.add(c.getCloseMobile());
            }
            if(StringUtils.isNotBlank(c.getCommonMobile())) {
                phoneList.add(c.getCommonMobile());
            }
        });
        List<PersonalContact> personalContactList = personalContactRepository.findByCaseNumberInAndContValueIn(caseNumberList, phoneList);
        Map<String, List<PersonalContact>> personalMap = personalContactList.stream().collect(Collectors.groupingBy(PersonalContact::getCaseNumber));
        outSourceCustomers.forEach(c -> {
            List<PersonalContact> contactList = personalMap.get(c.getCustomerNo());
            if (CollectionUtils.isNotEmpty(contactList)) {
                for (PersonalContact personalContact : contactList) {
                    if (Objects.equals(personalContact.getPausePhone(), CommonFlag.YES) || Objects.equals(personalContact.getPauseSms(), CommonFlag.YES)) {
                        if(Objects.equals(c.getCloseMobile(),personalContact.getContValue())){
                            c.setCloseName("");
                            c.setCloseMobile("");
                        }
                        if(Objects.equals(c.getCommonMobile(),personalContact.getContValue())){
                            c.setCommonName("");
                            c.setCommonMobile("");
                        }
                    }
                }
            }
        });
    }

}
