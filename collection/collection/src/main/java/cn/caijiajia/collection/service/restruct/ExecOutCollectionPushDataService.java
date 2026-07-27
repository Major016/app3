package cn.caijiajia.collection.service.restruct;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;



/**
 * @author changyong
 * @date 2020/12/1 | 11:31 上午
 * @Description: 执行推送任务
 */
@Slf4j
@Component
public class ExecOutCollectionPushDataService {

//    @Autowired
//    private ColOutsourceTaskMockMapper colOutsourceTaskMockMapper;
//
//    @Autowired
//    private Configs configs;
//
//    @Autowired
//    private TCollectionUserPushDataService userPushDataService;
//
//    @Autowired
//    private TCollectionPushDataService pushDataService;
//
//
//
//    @Autowired
//    private TransmissionSendService transmissionSendService;
//
//    @Resource
//    private TCollectionUserPushDataMapper tCollectionUserPushDataMapper;
//
//    @Resource
//    private TCollectionPushDataMapper tCollectionPushDataMapper;
//
//    @Autowired
//    private TencentDelegator tencentDelegator;
//
//    @Autowired
//    private YdmDelegator ydmDelegator;
//
//    @Autowired
//    private WoYangDelegator woYangDelegator;
//
//    @Autowired
//    private MSDelegator msDelegator;
//
//
//
////    public void execTencentPushDataNoGateway(String batNo) {
////        if (StringUtils.isBlank(batNo)) {
////            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
////            batNo = sdf.format(new Date());
////        }
////        execUserPushData(batNo, BussActionEnum.ENTER.getCode(), "tencent_cuishou", configs.getTencentPushSize(), false);
////        execUserPushData(batNo, BussActionEnum.ENTER.getCode(), "tencent_reminder", configs.getTencentPushSize(), true);
////    }
//
//    private void execPushData(String batNo, String bussAction, String supplierCode, Integer limit, Boolean isReminder) {
//        Boolean flag = true;
//        do {
//            List<TCollectionPushData> tCollectionPushDataList = pushDataService.queryToBePushData(batNo, BussActionEnum.ENTER.getCode(), supplierCode, configs.getTencentPushSize());
//            if (CollectionUtils.isEmpty(tCollectionPushDataList)) {
//                flag = false;
//            } else {
//                if (supplierCode.contains("tencent")) {
//                    this.uploadTencentData(tCollectionPushDataList, false, isReminder);
//                } else if (supplierCode.contains("woyang")) {
//                    this.uploadWoYangData(tCollectionPushDataList, false, isReminder);
//                }
//            }
//        } while (flag);
//    }
//
//    private void execUserPushData(String batNo, String bussAction, String supplierCode, Integer limit, Boolean isReminder) {
//        Boolean flag = true;
//        do {
//            List<TCollectionUserPushData> tCollectionUserPushDataList = userPushDataService.queryToBePushData(batNo, BussActionEnum.ENTER.getCode(), supplierCode, configs.getTencentPushSize());
//            if (CollectionUtils.isEmpty(tCollectionUserPushDataList)) {
//                flag = false;
//            } else {
//                List<TCollectionPushData> data = new ArrayList<>();
//                for (TCollectionUserPushData tCollectionUserPushData : tCollectionUserPushDataList) {
//                    TCollectionPushData tCollectionPushData = new TCollectionPushData();
//                    BeanUtils.copyProperties(tCollectionUserPushData, tCollectionPushData);
//                    data.add(tCollectionPushData);
//                }
//                this.uploadTencentData(data, true, isReminder);
//            }
//        } while (flag);
//    }
//
//    private void uploadTencentData(List<TCollectionPushData> data, Boolean isUser, Boolean isReminder) {
//        if (CollectionUtils.isNotEmpty(data)) {
//            // 异常订单
//            List<Long> errorIds = Lists.newArrayList();
//            // 推送期间还款了，就停止推送
//            List<Long> successIds = Lists.newArrayList();
//            // 1、生成cvs文件
//            StringBuffer sb = new StringBuffer();
//            if (isReminder) {
//                sb.append("H,SERVICE_TYPE,ACCT_UID,FULLNAME,GENDER,CARD_BINDED_MOBILE,REGISTER_MOBILE,PRODUCT_CHANNEL,PRODUCT_CD,DUE_DAYS,CURR_PAY_AMT,LOAN_TOTAL_AMT,APPLY_DATE,CURR_PAY_DATE");
//                sb.append("\r\n");
//            } else {
//                C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get("tencent_" + data.get(0).getQueueId());
//                if (outSourceConf.isUploadConcatName()) {
//                    sb.append("H,SERVICE_TYPE,ACCT_UID,FULLNAME,GENDER,CARD_BINDED_MOBILE,REGISTER_MOBILE,PRODUCT_CHANNEL,PRODUCT_CD,DUE_DAYS,CURR_PAY_AMT,LOAN_TOTAL_AMT,APPLY_DATE,CURR_PAY_DATE,CONTACT_NAME,CONTACT_PERSON_MOBILE,CONTACT_RELATION");
//                    sb.append("\r\n");
//                } else {
//                    sb.append("H,SERVICE_TYPE,ACCT_UID,FULLNAME,GENDER,CARD_BINDED_MOBILE,REGISTER_MOBILE,PRODUCT_CHANNEL,PRODUCT_CD,DUE_DAYS,CURR_PAY_AMT,LOAN_TOTAL_AMT,APPLY_DATE,CURR_PAY_DATE,CONTACT_PERSON_MOBILE,CONTACT_RELATION");
//                    sb.append("\r\n");
//                }
//            }
//            List<ColOutsourceTaskMock> colOutsourceTaskMockList = new ArrayList<>();
//            for (TCollectionPushData tCollectionPushData : data) {
//                ReminderTaskConf.OutSourceConf outSourceConf = configs.getReminderTaskConf().getOutSourceConfMap().get("tencent_" + tCollectionPushData.getQueueId());
//                C2OParamConf.OutSourceConf c2oOutSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get("tencent_" + tCollectionPushData.getQueueId());
//                try {
//                    StringBuffer line = new StringBuffer();
//                    // 服务类型  A：催收； N: 提醒
//                    if (isReminder) {
//                        line.append(",N,");
//                    } else {
//                        line.append(",A,");
//                    }
//                    line.append(tCollectionPushData.getCustNo());
//                    line.append(",");
//                    line.append(tCollectionPushData.getCustName());
//                    line.append(",");
//                    if (StringUtils.isNotBlank(tCollectionPushData.getGender())) {
//                        line.append(tCollectionPushData.getGender().equals("528") ? "F" : "M");
//                    } else if (StringUtils.isNotBlank(tCollectionPushData.getCustCertNo())) {
//                        line.append(IdNoUtils.idNOToSex(tCollectionPushData.getCustCertNo()) == 0 ? "F" : "M");
//                    } else {
//                        line.append("");
//                    }
//                    line.append(",");
//                    line.append(tCollectionPushData.getCustPhn());
//                    line.append(",");
//                    line.append(tCollectionPushData.getCustPhn());
//                    line.append(",022,");
//                    if (isReminder) {
//                        line.append(outSourceConf.getProductCd());
//                    } else {
//                        line.append(c2oOutSourceConf.getProductCd());
//                    }
//                    line.append(",");
//                    line.append(tCollectionPushData.getOverdueDays());
//                    line.append(",");
//                    line.append(tCollectionPushData.getOverdueAmount().doubleValue());
//                    line.append(",");
//                    line.append(tCollectionPushData.getOverdueAmount().doubleValue());
//                    line.append(",");
//                    line.append(DateUtils.convert2Str(tCollectionPushData.getMinCreatedDate()));
//                    line.append(",");
//                    line.append(DateUtils.convert2Str(tCollectionPushData.getLongestExceedDate()));
//                    //催收还需要添加联系人信息
//                    if (!isReminder) {
//                        line.append(",");
//                        // 联系人信息
//                        if (c2oOutSourceConf.isUploadConcatName()) {
//                            line.append(tCollectionPushData.getCttName());
//                            line.append(",");
//                        }
//                        line.append(tCollectionPushData.getCttPhn());
//                        line.append(",");
//                        line.append(StringUtils.isNotBlank(tCollectionPushData.getRltCus()) ? (tCollectionPushData.getRltCus().equals("530") ? "PA" : "BR") : "MA");
//                    }
//                    sb.append(line);
//                    if (configs.getSaveReqFlag() == 1) {
//                        try {
//                            ColOutsourceTaskMock colOutsourceTaskMock = new ColOutsourceTaskMock();
//                            colOutsourceTaskMock.setAcctUid(tCollectionPushData.getCustNo());
//                            colOutsourceTaskMock.setEnterNumDate(Long.valueOf(tCollectionPushData.getBatNo()));
//                            colOutsourceTaskMock.setSourceId("tencent");
//                            colOutsourceTaskMock.setType("new");
//                            colOutsourceTaskMock.setUploadJson(line.toString());
//                            colOutsourceTaskMockList.add(colOutsourceTaskMock);
//                        } catch (Exception e) {
//                            log.error("colOutsourceTaskMock={}", e);
//                        }
//                    }
//                    sb.append("\r\n");
//                    successIds.add(tCollectionPushData.getId());
//                } catch (Exception e) {
//                    errorIds.add(tCollectionPushData.getId());
//                    log.error("委外重构-腾讯云，组装csv文件异常：{}", JSONObject.toJSONString(tCollectionPushData), e);
//                }
//            }
//            if (CollectionUtil.isNotEmpty(colOutsourceTaskMockList)) {
//                try {
//                    colOutsourceTaskMockMapper.batchInsert(colOutsourceTaskMockList);
//                } catch (Exception e) {
//                    log.error("colOutsourceTaskMock batchInsert ={}", e);
//                }
//            }
//            String fileName = UUID.randomUUID().toString() + ".csv";
//            // 2、直接上传文件二进制数据
//            if (StringUtils.isNotEmpty(sb.toString())) {
//                if (configs.getTencentMock() == 0) {
//                    //3、调取腾讯云上传接口，上传数据
//                    try {
//                        Map<String, OutSourceParamConf> outSourceParamConfMap = configs.getOutSourceParamConfMap();
//                        OutSourceParamConf outSourceParamConf = outSourceParamConfMap.get("tencent_ai");
//                        UploadDataFileResponse uploadDataFileResponse =
//                                tencentDelegator.importCase(
//                                        outSourceParamConf,
//                                        sb.toString().getBytes("GBK"),
//                                        fileName);
//                    } catch (Exception e) {
//                        errorIds.addAll(successIds);
//                        successIds = new ArrayList<>();
//                        log.error("委外重构-腾讯云上传数据异常：{}", e);
//                    }
//                } else {
//                    log.info("腾讯推送接口未开启");
//                }
//            }
//            //更新数据状态
//            if (CollectionUtil.isNotEmpty(errorIds)) {
//                if (isUser) {
//                    tCollectionUserPushDataMapper.batchUpdateStatus(errorIds, PushStatusEnum.EXCEPTION.getCode());
//                } else {
//                    tCollectionPushDataMapper.batchUpdateStatus(errorIds, PushStatusEnum.EXCEPTION.getCode());
//                }
//
//            }
//            if (CollectionUtil.isNotEmpty(successIds)) {
//                if (isUser) {
//                    tCollectionUserPushDataMapper.batchUpdateStatus(successIds, PushStatusEnum.FINISH.getCode());
//                } else {
//                    tCollectionPushDataMapper.batchUpdateStatus(successIds, PushStatusEnum.FINISH.getCode());
//                }
//            }
//        }
//    }
//
////    public void execWoyangPushData(String batNo) {
////        if (StringUtils.isBlank(batNo)) {
////            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
////            batNo = sdf.format(new Date());
////        }
////        execPushData(batNo, BussActionEnum.ENTER.getCode(), "woyang_cuishou", configs.getWoyangPushSize(), false);
////        execPushData(batNo, BussActionEnum.ENTER.getCode(), "woyang_reminder", configs.getWoyangPushSize(), true);
////    }
//
//
//    private void uploadWoYangData(List<TCollectionPushData> data, Boolean isUser, Boolean isReminder) {
//        if (CollectionUtils.isNotEmpty(data)) {
//            // 1、生成cust文件  - 客户信息
//            StringBuffer custSb = new StringBuffer();
//            // 1、生成acct文件 - 订单信息
//            StringBuffer acctSb = new StringBuffer();
//            // 异常订单
//            List<Long> errorIds = Lists.newArrayList();
//            // 推送期间还款了，就停止推送
//            List<Long> successIds = Lists.newArrayList();
//            List<ColOutsourceTaskMock> colOutsourceTaskMockList = new ArrayList<>();
//            for (TCollectionPushData tCollectionPushData : data) {
//                ReminderTaskConf.OutSourceConf outSourceConf = configs.getReminderTaskConf().getOutSourceConfMap().get("woyang_" + tCollectionPushData.getQueueId());
//                C2OParamConf.OutSourceConf c2oOutSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get("woyang_" + tCollectionPushData.getQueueId());
//                try {
//                    // 1、生成cust文件  - 客户信息
//                    StringBuffer custSbTmp = new StringBuffer();
//                    // 1、生成acct文件 - 订单信息
//                    StringBuffer acctSbTmp = new StringBuffer();
//                    custSbTmp.append("huanbei|");
//                    custSbTmp.append(tCollectionPushData.getCustNo());
//                    custSbTmp.append("|");
//                    custSbTmp.append(tCollectionPushData.getCustPhn());
//                    custSbTmp.append("|");
//                    custSbTmp.append(tCollectionPushData.getCustName());
//                    custSbTmp.append("|");
//                    if (StringUtils.isNotBlank(tCollectionPushData.getGender())) {
//                        if (tCollectionPushData.getGender().equals("527")) {
//                            custSbTmp.append("1");
//                        } else if (tCollectionPushData.getGender().equals("528")) {
//                            custSbTmp.append("2");
//                        } else {
//                            if (StringUtils.isNotBlank(tCollectionPushData.getCustCertNo())) {
//                                custSbTmp.append(IdNoUtils.idNOToSex(tCollectionPushData.getCustCertNo()) == 0 ? "F" : "M");
//                            } else {
//                                custSbTmp.append("");
//                            }
//                        }
//                    }
//                    custSbTmp.append("|");
//                    // 信用分
//                    custSbTmp.append(tCollectionPushData.getM3Sorce());
//                    custSbTmp.append("|");
//                    // 最高逾期周期
//                    if (isReminder) {
//                        custSbTmp.append("0");
//                    } else {
//                        custSbTmp.append(tCollectionPushData.getMaxMNum() > 4 ? 4 : tCollectionPushData.getMaxMNum());
//                    }
//                    custSbTmp.append("|");
//                    // 策略id 配置为0
//                    if (isReminder) {
//                        custSbTmp.append(outSourceConf.getGroupId());
//                    } else {
//                        custSbTmp.append(c2oOutSourceConf.getGroupId());
//                    }
//                    custSbTmp.append("\r\n");
//
//                    acctSbTmp.append("huanbei|");
//                    acctSbTmp.append(tCollectionPushData.getCustNo());
//                    acctSbTmp.append("|");
//                    acctSbTmp.append(tCollectionPushData.getOrderNo());
//                    acctSbTmp.append("|");
//                    acctSbTmp.append(tCollectionPushData.getOverdueAmount().multiply(new BigDecimal(100)).longValue());
//                    acctSbTmp.append("|");
//                    // 逾期天数 传 0
//                    if (isReminder) {
//                        acctSbTmp.append("0");
//                    } else {
//                        acctSbTmp.append(tCollectionPushData.getOverdueDays());
//                    }
//                    acctSbTmp.append("|");
//                    // 存款卡尾号
//                    if (StringUtils.isNotBlank(tCollectionPushData.getCustBankcardNo())) {
//                        acctSbTmp.append(tCollectionPushData.getCustBankcardNo().substring(tCollectionPushData.getCustBankcardNo().length() - 4));
//                    }
//                    acctSbTmp.append("|");
//                    // 存款银行
//                    acctSbTmp.append(tCollectionPushData.getCustBankcardName());
//                    acctSbTmp.append("|");
//                    // 待还期数
//                    acctSbTmp.append(tCollectionPushData.getOverdueStage());
//                    acctSbTmp.append("|");
//                    // 总期数
//                    acctSbTmp.append(tCollectionPushData.getTotalStage());
//                    acctSbTmp.append("|");
//                    // 是否委案结束
//                    acctSbTmp.append("");
//                    acctSbTmp.append("\r\n");
//
//                    if (configs.getSaveReqFlag() == 1) {
//                        try {
//                            ColOutsourceTaskMock colOutsourceTaskMock = new ColOutsourceTaskMock();
//                            colOutsourceTaskMock.setAcctUid(tCollectionPushData.getCustNo());
//                            colOutsourceTaskMock.setEnterNumDate(Long.valueOf(tCollectionPushData.getBatNo()));
//                            colOutsourceTaskMock.setSourceId("woyang");
//                            colOutsourceTaskMock.setType("new");
//                            colOutsourceTaskMock.setUploadJson(custSbTmp.toString() + acctSbTmp.toString());
//                            colOutsourceTaskMockList.add(colOutsourceTaskMock);
//                        } catch (Exception e) {
//                            log.error("colOutsourceTaskMock={}", e);
//                        }
//                    }
//                    custSb.append(custSbTmp);
//                    acctSb.append(acctSbTmp);
//                    successIds.add(tCollectionPushData.getId());
//                } catch (Exception e) {
//                    errorIds.add(tCollectionPushData.getId());
//                    log.warn("上传数据到沃央，组装文件异常：{}", e);
//                }
//            }
//            if (CollectionUtil.isNotEmpty(colOutsourceTaskMockList)) {
//                try {
//                    colOutsourceTaskMockMapper.batchInsert(colOutsourceTaskMockList);
//                } catch (Exception e) {
//                    log.error("colOutsourceTaskMock batchInsert ={}", e);
//                }
//            }
//            if (StringUtils.isNotEmpty(custSb.toString())) {
//                String contentCust = custSb.toString();
//                String contentAcct = acctSb.toString();
//
//                OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("woyang_ai");
//                if(outSourceParamConf.isWoyangEncodeOpening()){
//                    String woyangEncodeRules = outSourceParamConf.getWoyangEncodeRules();
//                    if(StringUtils.isBlank(woyangEncodeRules)){
//                        log.error("加密woyang文件异常，woyangEncodeRules为空");
//                    }
//                    contentCust = AESUtils.AESEncode(custSb.toString(),woyangEncodeRules);
//                    contentAcct = AESUtils.AESEncode(acctSb.toString(),woyangEncodeRules);
//                    log.info("exeOutCollectionPushDataService加密文件完成");
//
//                }
//
//                String fileNameDate = DateUtils.convert2Str(new Date(), "yyyyMMddHHmmss");
//                String fileFolderDate = DateUtils.convert2Str(new Date(), "yyyyMMdd");
//                if (configs.getWoyangMock() == 1) {
//                    fileFolderDate = fileFolderDate + "mock";
//                }
//
//                String m0 = "";
//                if (isReminder) {
//                    m0 = "MO";
//                }
//                String custFileName = "huanbei-" + fileNameDate + m0 + "-cust.txt";
//                String custFileEndName = "huanbei-" + fileNameDate + m0 + "-cust.end";
//                String acctFileName = "huanbei-" + fileNameDate + m0 + "-acct.txt";
//                String acctFileEndName = "huanbei-" + fileNameDate + m0 + "-acct.end";
//
//                try {
//                    woYangDelegator.uploadFile(new ByteArrayInputStream(contentCust.getBytes("UTF-8")), fileFolderDate, custFileName);
//                    woYangDelegator.uploadFile(new ByteArrayInputStream(contentAcct.getBytes("UTF-8")), fileFolderDate, acctFileName);
//                    woYangDelegator.uploadFile(new ByteArrayInputStream("end".getBytes("UTF-8")), fileFolderDate, custFileEndName);
//                    woYangDelegator.uploadFile(new ByteArrayInputStream("end".getBytes("UTF-8")), fileFolderDate, acctFileEndName);
//                } catch (Exception e) {
//                    log.error("沃泱上传数据异常; records:{}; ids:{} ,e :{} ", data.size(), successIds, e);
//                    errorIds.addAll(successIds);
//                    successIds = new ArrayList<>();
//                }
//            }
//            //更新数据状态
//            if (CollectionUtil.isNotEmpty(errorIds)) {
//                if (isUser) {
//                    tCollectionUserPushDataMapper.batchUpdateStatus(errorIds, PushStatusEnum.EXCEPTION.getCode());
//                } else {
//                    tCollectionPushDataMapper.batchUpdateStatus(errorIds, PushStatusEnum.EXCEPTION.getCode());
//                }
//
//            }
//            if (CollectionUtil.isNotEmpty(successIds)) {
//                if (isUser) {
//                    tCollectionUserPushDataMapper.batchUpdateStatus(successIds, PushStatusEnum.FINISH.getCode());
//                } else {
//                    tCollectionPushDataMapper.batchUpdateStatus(successIds, PushStatusEnum.FINISH.getCode());
//                }
//            }
//        }
//    }
//
//
////    public void execWoyangUpdateData(String batNo) {
////        if (StringUtils.isBlank(batNo)) {
////            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
////            batNo = sdf.format(new Date());
////        }
////        List<TCollectionPushData> tCollectionPushDataList = this.queryToUpdateData(batNo, "woyang");
////        this.woyangUpdate(tCollectionPushDataList);
////    }
//
////    public void execTencentUpdateData(String batNo) {
////        if (StringUtils.isBlank(batNo)) {
////            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
////            batNo = sdf.format(new Date());
////        }
////        List<TCollectionUserPushData> tCollectionUserPushDataList = this.queryUserToUpdateData(batNo, "tencent");
////        log.info("tCollectionUserPushDataList size={}", tCollectionUserPushDataList.size());
////        this.tencentUpdate(tCollectionUserPushDataList);
////    }
//
//    private List<TCollectionPushData> queryToUpdateData(String batNo, String supplierCode) {
//        TCollectionPushDataExample tCollectionPushDataExample = new TCollectionPushDataExample();
//        List<String> bussActionList = new ArrayList<>();
//        bussActionList.add(BussActionEnum.GETOUT.getCode());
//        bussActionList.add(BussActionEnum.UPDATE.getCode());
//        tCollectionPushDataExample.createCriteria().andBatNoEqualTo(batNo).andBussActionIn(bussActionList).andSupplierCodeLike(supplierCode + "_%")
//                .andPushStatusEqualTo(PushStatusEnum.INIT.getCode());
//        PageHelper.startPage(0, configs.getWoyangPushSize());
//        return tCollectionPushDataMapper.selectByExample(tCollectionPushDataExample);
//    }
//
//    private List<TCollectionUserPushData> queryUserToUpdateData(String batNo, String supplierCode) {
//        TCollectionUserPushDataExample tCollectionUserPushDataExample = new TCollectionUserPushDataExample();
//        List<String> bussActionList = new ArrayList<>();
//        bussActionList.add(BussActionEnum.GETOUT.getCode());
//        bussActionList.add(BussActionEnum.UPDATE.getCode());
//        tCollectionUserPushDataExample.createCriteria().andBatNoEqualTo(batNo).andBussActionIn(bussActionList).andSupplierCodeLike(supplierCode + "_%")
//                .andPushStatusEqualTo(PushStatusEnum.INIT.getCode());
//        PageHelper.startPage(0, configs.getTencentPushSize());
//        return tCollectionUserPushDataMapper.selectByExample(tCollectionUserPushDataExample);
//    }
//
//    public void tencentUpdate(List<TCollectionUserPushData> data) {
//        List successIds = Lists.newArrayList();
//        List errorIds = Lists.newArrayList();
//        List mockIds = Lists.newArrayList();
//        List ids = Lists.newArrayList();
//        List<String> head = Lists.newArrayList();
//        head.add("RECORD_TYPE");
//        head.add("ACCT_UID");
//        head.add("PASS_DUE_AMT");
//        head.add("REMAIN_AMT_BAL");
//        head.add("REMAIN_AMT_INT");
//        head.add("REMAIN_AMT_PEN");
//        head.add("REMAIN_AMT_OTH");
//        head.add("TERMINATE_FLAG");
//        head.add("TERMINATE_REASON");
//        List<List<String>> body = Lists.newArrayList();
//        for (TCollectionUserPushData a : data) {
//            ids.add(a.getId());
//            List<String> b = Lists.newArrayList();
//            b.add("D");
//            b.add(a.getCustNo());
//            // 应还金额为0，就停止催收
//            if (a.getOverdueAmount().compareTo(new BigDecimal("0.00")) == 0) {
//                b.add("0");
//                b.add("0");
//                b.add("0");
//                b.add("0");
//                b.add("0");
//                b.add("Y");
//                b.add("B");
//            } else {
//                b.add(a.getOverdueAmount().toPlainString());
//                b.add("0");
//                b.add("0");
//                b.add("0");
//                b.add("0");
//                b.add("N");
//                b.add("B");
//            }
//
//            body.add(b);
//        }
//        log.info("body={}", body);
//        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("tencent_ai");
//        if (configs.getTencentMock() == 0) {
//            try {
//                byte[] fileByte = writeV2007(head, body);
//                String fileName = "tencent_update_" + LocalDateTime.now().toString("yyyyMMddHHmmsss") + ".xlsx";
//                // 2、直接上传文件二进制数据
//                if (fileByte.length > 0) {
//                    tencentDelegator.updateCase(outSourceParamConf, fileByte, fileName);
//                    successIds.addAll(ids);
//                }
//            } catch (Exception e) {
//                log.error("更新数据到腾讯云异常：", e);
//                errorIds.addAll(ids);
//            }
//        } else {
//            log.info("腾讯mock已开启");
//            mockIds.addAll(ids);
//        }
//
//        //更新数据状态
//        if (CollectionUtil.isNotEmpty(errorIds)) {
//            tCollectionUserPushDataMapper.batchUpdateStatus(errorIds, PushStatusEnum.EXCEPTION.getCode());
//        }
//        if (CollectionUtil.isNotEmpty(successIds)) {
//            tCollectionUserPushDataMapper.batchUpdateStatus(successIds, PushStatusEnum.FINISH.getCode());
//        }
//        if (CollectionUtil.isNotEmpty(mockIds)) {
//            tCollectionUserPushDataMapper.batchUpdateStatus(mockIds, PushStatusEnum.MOCK_FINISH.getCode());
//        }
//    }
//
//    public void woyangUpdate(List<TCollectionPushData> data) {
//        List successIds = Lists.newArrayList();
//        List errorIds = Lists.newArrayList();
//        List mockIds = Lists.newArrayList();
//        for (TCollectionPushData tCollectionPushData : data) {
//            try {
//                RepayRecordReq repayRecordReq;
//                // 应还金额为0，就停止催收
//                if (tCollectionPushData.getOverdueAmount().compareTo(new BigDecimal("0.00")) == 0) {
//                    repayRecordReq = RepayRecordReq
//                            .builder()
//                            .custNo(tCollectionPushData.getCustNo())
//                            .orderNo(tCollectionPushData.getOrderNo())
//                            .repayAmt("0")
//                            .flag("1")
//                            .build();
//                } else {
//                    repayRecordReq = RepayRecordReq
//                            .builder()
//                            .custNo(tCollectionPushData.getCustNo())
//                            .orderNo(tCollectionPushData.getOrderNo())
//                            .repayAmt(tCollectionPushData.getOverdueAmount().toPlainString())
//                            .flag("0")
//                            .build();
//                }
//                if (configs.getWoyangMock() == 0) {
//                    RepayRecordResp res = woYangDelegator.repayRecord(repayRecordReq);
//                    if (res != null && "1".equals(res.getRetCode())) {
//                        successIds.add(tCollectionPushData.getId());
//                    } else if (res == null || "-1".equals(res.getRetCode())) {
//                        errorIds.add(tCollectionPushData.getId());
//                        log.error("调取沃泱更新接口异常：{}，{}，{}", JSONObject.toJSONString(repayRecordReq), JSONObject.toJSONString(res), JSONObject.toJSONString(tCollectionPushData));
//                    } else {
//                        errorIds.add(tCollectionPushData.getId());
//                        log.info("调取沃泱更新接口：{}，{}", JSONObject.toJSONString(res), JSONObject.toJSONString(tCollectionPushData));
//                    }
//                } else {
//                    log.info("沃泱更新接口未开启");
//                    mockIds.add(tCollectionPushData.getId());
//                }
//            } catch (Exception e) {
//                errorIds.add(tCollectionPushData.getId());
//                log.warn("调取沃央停催接口异常：{}，{}", JSONObject.toJSONString(tCollectionPushData), JSONObject.toJSONString(tCollectionPushData), e);
//            }
//
//        }
//        //更新数据状态
//        if (CollectionUtil.isNotEmpty(errorIds)) {
//            tCollectionPushDataMapper.batchUpdateStatus(errorIds, PushStatusEnum.EXCEPTION.getCode());
//        }
//        if (CollectionUtil.isNotEmpty(successIds)) {
//            tCollectionPushDataMapper.batchUpdateStatus(successIds, PushStatusEnum.FINISH.getCode());
//        }
//        if (CollectionUtil.isNotEmpty(mockIds)) {
//            tCollectionPushDataMapper.batchUpdateStatus(mockIds, PushStatusEnum.MOCK_FINISH.getCode());
//        }
//
//    }
//
//    public byte[] writeV2007(List<String> head, List<List<String>> body) throws IOException {
//        ByteArrayOutputStream out = new ByteArrayOutputStream();
//        ExcelWriter writer = new ExcelWriter(out, ExcelTypeEnum.XLSX, false);
//        Sheet sheet1 = new Sheet(1, 0);
//        sheet1.setSheetName("DATA");
//
//        List<List<String>> data = new ArrayList<>();
//        data.add(head);
//
//        for (List<String> b : body) {
//            data.add(b);
//        }
//        writer.write0(data, sheet1);
//        writer.finish();
//
//        out.close();
//
//        return out.toByteArray();
//    }
//
//    public Map<String, List<Long>> kunliUpdate(List<TCollectionUserPushData> data) {
//        Map<String, List<Long>> result = Maps.newHashMap();
//        result.put("successIds", Lists.newArrayList());
//        result.put("errorIds", Lists.newArrayList());
//        List<Long> ids = data.stream().map(TCollectionUserPushData::getId).collect(Collectors.toList());
//
//        UpdateCaseReq req = new UpdateCaseReq();
//
//        //1、1  停催
//        List<UpdateCaseReq.Case> list = new ArrayList<UpdateCaseReq.Case>();
//
//        for (TCollectionUserPushData d : data) {
//            UpdateCaseReq.Case caseReq = UpdateCaseReq.Case
//                    .builder()
//                    .batchNo(JSON.parseObject(d.getCustParam()).getString("batchNo"))
//                    .caseId(d.getCustNo())
//                    .build();
//
//            // 应还金额为0，就停止催收
//            if (d.getOverdueAmount().compareTo(new BigDecimal("0.00")) == 0) {
//                caseReq.setCaseStatus("核实还款");
//            } else {
//                caseReq.setOverdueAmount(d.getOverdueAmount().toString());
//                caseReq.setOverdueDates(d.getOverdueDays());
//            }
//
//            list.add(caseReq);
//        }
//
//        req.setCases(list);
//
//        //1、2 更新
//        UpdateCaseResp res = ydmDelegator.updateCase(req);
//
//        if (res.isSuccess()) {
//            result.get("successIds").addAll(ids);
//        } else {
//            result.get("errorIds").addAll(ids);
//            log.error("调取云电猫停催接口异常：" + JSONObject.toJSONString(res));
//        }
//
//        return result;
//    }
//
//    public Map<String, List<Long>> mashangUpdate(List<TCollectionUserPushData> data) {
//        Map<String, List<Long>> result = Maps.newHashMap();
//        result.put("successIds", Lists.newArrayList());
//        result.put("errorIds", Lists.newArrayList());
//
//        //1、1  停催数据包，上传的taskcode可能不一样，所以分开来做更新
//        Map<String, List<OpenBatchCallListReq.TaskInfoBO>> req = Maps.newHashMap();
//
//        for (TCollectionUserPushData d : data) {
//            OpenBatchCallListReq.TaskInfoBO taskInfo;
//            // 说明过程中已经还款
//            if (d.getOverdueAmount().compareTo(new BigDecimal("0.00")) == 0) {
//                // 已还款的只需传参：客户号及金额（0），调用马上更新接口，即可停催
//                taskInfo = OpenBatchCallListReq.TaskInfoBO.builder()
//                        .id(d.getId())
//                        .audioRecordCode(d.getCustNo())
//                        .amount("0")
//                        .build();
//            } else {
//                String gender = "";
//                int genderInt = idNOToSex(d.getCustCertNo());
//                if (genderInt == 1) {
//                    gender = "先生";
//                } else if (genderInt == 0) {
//                    gender = "女士";
//                }
//                taskInfo = OpenBatchCallListReq.TaskInfoBO.builder()
//                        .id(d.getId())
//                        .audioRecordCode(d.getCustNo())
//                        .name(d.getCustName())
//                        .phoneNumber(d.getCustPhn())
//                        .gender(gender)
//                        .loanDate(DateUtils.formatDate(d.getMinCreatedDate()))
//                        .bankCode(d.getCustBankcardNo())
//                        .repDate(DateUtils.formatDate(d.getLongestExceedDate()))
//                        .amount(d.getOverdueAmount() + "")
//                        .ovdDay(DateUtils.daysBt(new Date(), d.getLongestExceedDate()) + "")
//                        .build();
//            }
//
//            String taskCode = JSON.parseObject(d.getCustParam()).getString("taskCode");
//            List<OpenBatchCallListReq.TaskInfoBO> toUpdateTaskList = Lists.newArrayList();
//            if (req.get(taskCode) != null) {
//                toUpdateTaskList = req.get(taskCode);
//                toUpdateTaskList.add(taskInfo);
//            } else {
//                toUpdateTaskList.add(taskInfo);
//            }
//            req.put(taskCode, toUpdateTaskList);
//        }
//
//        Iterator<String> iterator = req.keySet().iterator();
//        while (iterator.hasNext()) {
//            String taskCode = iterator.next();
//            List<OpenBatchCallListReq.TaskInfoBO> toUpdateTaskList = req.get(taskCode);
//            //1、2 更新
//            BatchUpdateCallListResp updateCallListResp = msDelegator.updateCallTask(toUpdateTaskList, taskCode);
//            if ("10000".equals(updateCallListResp.getCode())) {
//                result.get("successIds").addAll(toUpdateTaskList.stream().map(OpenBatchCallListReq.TaskInfoBO::getId).collect(Collectors.toList()));
//            } else {
//                result.get("errorIds").addAll(toUpdateTaskList.stream().map(OpenBatchCallListReq.TaskInfoBO::getId).collect(Collectors.toList()));
//            }
//        }
//
//        return result;
//    }
//
//    // 识别性别，0：女，1：男
//    public static int idNOToSex(String idNO) {
//        int leh = idNO.length();
//        if (leh == 18) {
//            return Integer.parseInt(idNO.substring(16).substring(0, 1)) % 2;
//        } else {
//            return Integer.parseInt(idNO.substring(14, 15)) % 2;
//        }
//    }

}
