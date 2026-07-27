package cn.caijiajia.themis.application.service.law;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.converter.law.LawCaseInfoConverter;
import cn.caijiajia.themis.application.converter.law.LawContractInfoConverter;
import cn.caijiajia.themis.application.converter.sms.SmsRecordConverter;
import cn.caijiajia.themis.application.manager.file.OssManager;
import cn.caijiajia.themis.application.manager.law.LawBatchAuthManager;
import cn.caijiajia.themis.application.manager.general.TransferSubjectManager;
import cn.caijiajia.themis.application.manager.system.OperationLogManger;
import cn.caijiajia.themis.application.manager.system.SysRoleDataAuthManger;
import cn.caijiajia.themis.application.service.general.TransferSubjectService;
import cn.caijiajia.themis.application.service.system.CompanyService;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.FileUtil;
import cn.caijiajia.themis.application.utils.OldDateUtil;
import cn.caijiajia.themis.application.utils.StringConvertUtil;
import cn.caijiajia.themis.application.utils.WordTableUtils;
import cn.caijiajia.themis.domain.config.ContractConfig;
import cn.caijiajia.themis.domain.config.OssConfig;
import cn.caijiajia.themis.domain.config.TransferSubjectConfig;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.constant.ThreadPoolConstants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.law.LawContractInfoQueryReq;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.law.CompanyAssignedSubjectInfoResp;
import cn.caijiajia.themis.dto.resp.law.LawContractInfoResp;
import cn.caijiajia.themis.dto.vo.law.DebtContractCaseInfoVo;
import cn.caijiajia.themis.dto.vo.law.LawSmsReceiptExcelVo;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.ContractInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawBatchInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCaseMergeInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.SmsRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.excel.util.DateUtils;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The type Law contract service.
 *
 * @Author dengyuanshuai
 * @Description 协议服务
 * @Date 2023 /9/11
 */
@Slf4j
@Service
public class LawContractService {

    @Resource
    private LawContractInfoConverter lawContractInfoConverter;

    @Resource
    private ContractInfoDAO contractInfoDAO;

    @Resource
    private SysRoleDataAuthManger userRoleDataAuthManger;

    @Resource
    private LawBatchAuthManager lawBatchAuthManager;

    @Resource
    private TransferSubjectManager transferSubjectManager;

    @Resource
    private Configs configs;

    @Resource
    private OssManager ossManager;

    @Resource
    private OperationLogManger operationLogManger;

    @Resource
    private LawCaseMergeInfoDAO lawCaseMergeInfoDAO;

    @Resource
    private LawCaseInfoConverter lawCaseInfoConverter;

    @Resource
    private SmsRecordConverter smsRecordConverter;

    @Resource
    private LawBatchInfoDAO lawBatchInfoDAO;

    @Resource
    private SmsRecordDAO smsRecordDAO;

    @Resource(name = ThreadPoolConstants.THEMIS_CORE_EXECUTOR)
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Resource
    private CompanyService companyService;

    @Resource
    private TransferSubjectService transferSubjectService;

    /**
     * 生成债转协议&回购协议
     *
     * @param batchNo the batch no
     */
    public void generateDebtContract(String batchNo){
        LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(batchNo);
        List<CompanyAssignedSubjectInfoResp> companyAssignedSubjectInfoResps = companyService.queryCompanyAssignedSubjectInfoByCompanyCodeAndName(lawBatchInfo.getCompanyCode(),lawBatchInfo.getAssignedSubject());
        if (CollectionUtils.isEmpty(companyAssignedSubjectInfoResps)) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_ASSIGNED_SUBJECT_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_ASSIGNED_SUBJECT_NOT_EXIST_ERROR.getMsg());
        }
        CompanyAssignedSubjectInfoResp companyAssignedSubjectInfoResp = companyAssignedSubjectInfoResps.get(0);
        // 协议配置
        ContractConfig contractConfig = configs.getContractConfig();
        generateDebtContract(lawBatchInfo, companyAssignedSubjectInfoResp, contractConfig.getDebtTemplate(), ContractType.DEBT_FOR_DEBT_CONTRACT.name());
    }

    /**
     * 插入债转协议记录
     *
     * @param lawBatchInfo 批次
     */
    public void initDebtContract(LawBatchInfo lawBatchInfo) {
        try {
            // 校验是否生成过
            String batchNo = lawBatchInfo.getBatchNo();
            ContractInfoExample contractInfoExample = new ContractInfoExample();
            contractInfoExample.createCriteria()
                    .andBatchNoEqualTo(batchNo)
                    .andContractTypeEqualTo(ContractType.DEBT_FOR_DEBT_CONTRACT.name());
            int count = contractInfoDAO.countByExample(contractInfoExample);
            if (count > 0) {
                log.info("contract already insert,batchNo:{}", batchNo);
                return;
            }
            List<CompanyAssignedSubjectInfoResp> companyAssignedSubjectInfoResps = companyService.queryCompanyAssignedSubjectInfoByCompanyCode(lawBatchInfo.getCompanyCode());
            ContractInfo contractInfo = new ContractInfo();
            contractInfo.setBatchNo(batchNo);
            contractInfo.setCompanyCode(lawBatchInfo.getCompanyCode());
            contractInfo.setCompanyShortName(lawBatchInfo.getCompanyShortName());
            contractInfo.setTransferSubject(lawBatchInfo.getTransferSubject());
            if(CollectionUtils.isNotEmpty(companyAssignedSubjectInfoResps)){
                contractInfo.setAssignedSubject(companyAssignedSubjectInfoResps.get(0).getFullName());
            }
            String bizSerial = IdUtil.fastSimpleUUID();
            // 协议配置
            ContractConfig contractConfig = configs.getContractConfig();
            contractInfo.setContractNo(this.generateContractNo(contractConfig.getDebtTemplate()));
            contractInfo.setBizSerial(bizSerial);
            contractInfo.setContractType(ContractType.DEBT_FOR_DEBT_CONTRACT.name());
            contractInfo.setContractTime(new Date());
            contractInfo.setContractStatus(ContractStatus.INIT.name());
            contractInfo.setCreatedBy("system");
            contractInfo.setUpdatedBy("system");
            contractInfoDAO.insertSelective(contractInfo);
        }catch (Exception e){
            log.warn("initDebtContract:{}",lawBatchInfo,e);
        }

    }

    /**
     * 生成债转协议&回购协议
     *
     * @param lawBatchInfo                   the law batch info
     * @param companyAssignedSubjectInfoResp the company assigned subject info resp
     * @param templateCode                   the template code
     * @param contractType                   the contract type
     */
    public void generateDebtContract(LawBatchInfo lawBatchInfo, CompanyAssignedSubjectInfoResp companyAssignedSubjectInfoResp,String templateCode,String contractType) {
        SysUserBO userBO = UserContext.get();
        String batchNo = lawBatchInfo.getBatchNo();
        ContractInfoExample contractInfoExample = new ContractInfoExample();
        contractInfoExample.createCriteria().andBatchNoEqualTo(lawBatchInfo.getBatchNo()).andContractTypeEqualTo(ContractType.DEBT_FOR_DEBT_CONTRACT.name());
        List<ContractInfo> contractInfoList = contractInfoDAO.selectByExample(contractInfoExample);
        if(CollectionUtils.isEmpty(contractInfoList)) {
            return;
        }
        ContractInfo contractInfoDb = contractInfoList.get(0);
        if(contractInfoDb.getContractStatus().equals(ContractStatus.GENERATED.name())) {
            return;
        }

        String debtTemplate = Constants.OSS_CONTRACT_TEMPLATE_PATH + Constants.LAW_CONTRACT_DEBT_NAME;

        String debtTemplatePath = Constants.TMP_CONTRACT_FOLDER+IdUtil.fastSimpleUUID()+Constants.DOCX;





        String transferSubject = lawBatchInfo.getTransferSubject();
        TransferSubjectConfig transferSubjectConfig = transferSubjectManager.getTransferSubjectConfigByTransferSubject(transferSubject);
        //组装协议参数
        Map<String, String> params = new HashMap<>(12);
        params.put("transferSubjectName", transferSubjectConfig.getName());
        params.put("transferSubjectAddress", transferSubjectConfig.getAddress());
        params.put("transferSubjectSocialCreditCode", transferSubjectConfig.getCode());
        params.put("transferSubjectLegal", transferSubjectConfig.getLegal());
        params.put("assignedSubjectName", companyAssignedSubjectInfoResp.getFullName());
        params.put("assignedSubjectAddress", companyAssignedSubjectInfoResp.getAddress());
        params.put("assignedSubjectSocialCreditCode", companyAssignedSubjectInfoResp.getSocialCreditCode());
        params.put("assignedSubjectLegal", companyAssignedSubjectInfoResp.getLegalRepresentative());
        Date date = new Date();
        params.put("startYear",OldDateUtil.convert2Str(date, OldDateUtil.YYYY));
        params.put("startMonth",OldDateUtil.convert2Str(date, OldDateUtil.MM));
        params.put("startDay",OldDateUtil.convert2Str(date, OldDateUtil.DD));
        String contractNo = generateContractNo(templateCode);
        params.put("contractNoNew",contractNo);


        //批次中转让案件列表信息（需要控制最大条数）
        List<LawCaseMergeInfo> lawCaseMergeInfoList = lawCaseMergeInfoDAO.selectByBatchNoAndCaseStatusAndTagStatus(batchNo,
                Arrays.asList(LawCaseStatus.TO_SEND_TRANSFER_MSG.getCode(), LawCaseStatus.ENTRUSTED.getCode()),
                TagStatus.SUCCESS.getCode());
        if (CollectionUtils.isEmpty(lawCaseMergeInfoList)) {
            log.info("案件信息为空 batchNo:{}", batchNo);
            return;
        }
        List<DebtContractCaseInfoVo> debtContractCaseInfoVos = lawCaseMergeInfoList.stream().map(lawCaseInfoConverter::lawCaseMergeInfo2DebtContractCaseInfoVo).collect(Collectors.toList());
        List<String[]> listCon = debtContractCaseInfoVoFix(debtContractCaseInfoVos);
        String bizSerial = IdUtil.fastSimpleUUID();


        String contractOSSPath = transWord(params,listCon,debtTemplate,debtTemplatePath);

        ContractInfo contractInfo = new ContractInfo();
        contractInfo.setBatchNo(batchNo);
        contractInfo.setCompanyCode(lawBatchInfo.getCompanyCode());
        contractInfo.setCompanyShortName(lawBatchInfo.getCompanyShortName());
        contractInfo.setTransferSubject(lawBatchInfo.getTransferSubject());
        contractInfo.setAssignedSubject(companyAssignedSubjectInfoResp.getFullName());
        contractInfo.setContractNo(contractNo);
        contractInfo.setBizSerial(bizSerial);
        contractInfo.setContractType(contractType);
        contractInfo.setContractTime(new Date());

        contractInfo.setContractInfo(contractOSSPath);
        // 文件名称:【202410-SHUHE】债转协议
        String contractTypeDesc = ContractType.valueOf(contractType).getDesc();
        String fileName = Constants.CONTRACT_FILE_NAME.replaceAll("batchNo", batchNo)
                .replaceAll("contractTypeDesc", contractTypeDesc) + Constants.DOCX;
        contractInfo.setFileName(fileName);
        contractInfo.setContractStatus(ContractStatus.GENERATED.name());
        contractInfo.setCreatedBy(userBO.getRealName());
        contractInfo.setUpdatedBy(userBO.getRealName());
        contractInfo.setId(contractInfoDb.getId());
        contractInfoDAO.updateByPrimaryKeySelective(contractInfo);
    }

    /**
     * Trans word string.
     *
     * @param params the params
     * @param table  the table
     * @param source the source
     * @param target the target
     * @return the string
     */
    public String transWord(Map<String, String> params,List<String[]> table,String source,String target) {
        OssConfig ossConfig = configs.getOssConfig();
        InputStream inputStream = ossManager.tryDownloadFile(Constants.HUAN_BEI, ossConfig.getHuanbeiBucketName(), source);
        if (inputStream == null) {
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), ResponseCode.FILE_DOWNLOAD_ERROR.getMsg());
        }
        try{
            FileUtil.copyFile(inputStream,target);
            String fileName = IdUtil.fastSimpleUUID()+Constants.DOCX;
            String tempContract = Constants.TMP_CONTRACT_FOLDER+fileName;


            WordTableUtils.createWord(target,tempContract,params,table);

            File debtFile = new File(tempContract);
            String debtCntract = Constants.OSS_CONTRACT_PATH+"/"+fileName;
            ossManager.tryUploadFile(Constants.HUAN_BEI, ossConfig.getHuanbeiBucketName(),Constants.OSS_CONTRACT_PATH,debtFile);
            try{
                Files.delete(debtFile.toPath());
            }catch (Exception fe){
                log.warn("deletetransWord:{}",params,fe);
            }

            return debtCntract;
        }catch (Exception e){
            log.warn("transWord:{}",params,e);
            throw new CjjClientException(ResponseCode.CONTRACT_CREATE_ERROR.getCode(), ResponseCode.CONTRACT_CREATE_ERROR.getMsg());
        }




    }


    /**
     * 补全债转列表参数
     *
     * @param contractCaseInfoVos the contract case info vos
     * @return the list
     */
    public List<String[]> debtContractCaseInfoVoFix(List<DebtContractCaseInfoVo> contractCaseInfoVos){
        if(CollectionUtils.isEmpty(contractCaseInfoVos)){
            return new ArrayList<>();
        }
        ContractConfig contractConfig = configs.getContractConfig();
        String debtRemark = contractConfig.getDebtRemark();
        int i =1;
        List<String[]> list = new ArrayList<>();
        String[] temp = new String[6];
        for (DebtContractCaseInfoVo contractCaseInfoVo : contractCaseInfoVos) {
            contractCaseInfoVo.setId(i++);
            contractCaseInfoVo.setRemark(debtRemark);
            temp = new String[6];
            temp[0] = contractCaseInfoVo.getId().toString();
            temp[1] = contractCaseInfoVo.getOrderNo();
            temp[2] = contractCaseInfoVo.getUserName();
            temp[3] = contractCaseInfoVo.getIdNo();
            temp[4] = contractCaseInfoVo.getUnpaidAmt();
            temp[5] = contractCaseInfoVo.getRemark();
            list.add(temp);
        }
        return list;
    }

    /**
     * 协议信息分页查询
     *
     * @param req the req
     * @return PageResp<LawContractInfoResp> page resp
     */
    public PageResp<LawContractInfoResp> queryContractInfoPage(LawContractInfoQueryReq req) {
        SysUserBO sysUserBO = UserContext.get();
        ContractInfoExample contractInfoExample = new ContractInfoExample();
        ContractInfoExample.Criteria criteria = contractInfoExample.createCriteria();

        //数据权限
        if (userRoleDataAuthManger.isDataAuthSelf()) {
            return PageResp.empty();
        }
        if (userRoleDataAuthManger.isDataAuthDepartment()) {
            List<String> dataAuthCompanyCode = sysUserBO.getDataAuthCompanyCode();
            criteria.andCompanyCodeIn(dataAuthCompanyCode);
        }
        if (StringUtils.isNotBlank(req.getBatchNo())) {
            criteria.andBatchNoEqualTo(req.getBatchNo());
        }
        if (StringUtils.isNotBlank(req.getContractNo())) {
            criteria.andContractNoEqualTo(req.getContractNo());
        }
        if (StringUtils.isNotBlank(req.getCompanyShortName())) {
            criteria.andCompanyShortNameLike(StringConvertUtil.escapeAllLike_(req.getCompanyShortName()));
        }
        if (StringUtils.isNotBlank(req.getTransferSubject())) {
            criteria.andTransferSubjectEqualTo(req.getTransferSubject().trim());
        }
        if (StringUtils.isNotBlank(req.getAssignedSubject())) {
            criteria.andAssignedSubjectLike(StringConvertUtil.escapeAllLike_(req.getAssignedSubject()));
        }
        if (StringUtils.isNotBlank(req.getContractType())) {
            criteria.andContractTypeEqualTo(req.getContractType());
        }
        if (Objects.nonNull(req.getSignStartTime())) {
            criteria.andContractTimeGreaterThanOrEqualTo(req.getSignStartTime());
        }
        if (Objects.nonNull(req.getSignEndTime())) {
            criteria.andContractTimeLessThanOrEqualTo(req.getSignEndTime());
        }
        if (StringUtils.isNotBlank(req.getUpdatedBy())) {
            criteria.andUpdatedByEqualTo(req.getUpdatedBy());
        }
        criteria.andContractStatusNotEqualTo(ContractStatus.INIT.getCode());

        contractInfoExample.setOrderByClause("id desc");
        Page<ContractInfo> page = PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<ContractInfo> contractInfos = contractInfoDAO.selectByExample(contractInfoExample);
        if (CollectionUtils.isEmpty(contractInfos)) {
            return PageResp.empty();
        }
        List<LawContractInfoResp> lawContractInfoRespList = contractInfos.stream()
                .map(contractInfo -> {
                    LawContractInfoResp lawContractInfoResp = lawContractInfoConverter.contractInfo2LawContractInfoResp(contractInfo);
                    String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(lawContractInfoResp.getTransferSubject());
                    lawContractInfoResp.setTransferSubject(transferSubjectDesc);
                    return lawContractInfoResp;
                })
                .collect(Collectors.toList());
        return PageResp.of(page.getTotal(), page.getPages(), lawContractInfoRespList);
    }

    /**
     * 协议下载查看
     *
     * @param response     the response
     * @param contractId   the contract id
     * @param logOperation the log operation
     */
    public void downLoadOrViewContract(HttpServletResponse response, Long contractId, LogOperation logOperation) {
        ContractInfo contractInfo = contractInfoDAO.selectByPrimaryKey(contractId);
        if (Objects.isNull(contractInfo)) {
            throw new CjjClientException(ResponseCode.CONTRACT_RECORD_NOT_EXIST.getCode(), ResponseCode.CONTRACT_RECORD_NOT_EXIST.getMsg());
        }
        String companyCode = contractInfo.getCompanyCode();
        lawBatchAuthManager.checkBatchAuth(companyCode);
        if (StringUtils.isBlank(contractInfo.getContractInfo())) {
            throw new CjjClientException(ResponseCode.CONTRACT_INFO_EMPTY_ERROR.getCode(), ResponseCode.CONTRACT_INFO_EMPTY_ERROR.getMsg());
        }
        // 操作日志
        Map<String, String> param = new HashMap<>(1);
        param.put("contractNo", contractInfo.getContractNo());
        operationLogManger.addOperationLog(logOperation, param);
        // 文件名称
        String fileName = contractInfo.getFileName();
        if (StringUtils.isBlank(fileName)) {
            // 组装默认文件名称
            String suffix = contractInfo.getContractInfo().substring(contractInfo.getContractInfo().lastIndexOf("."));
            fileName = contractInfo.getBatchNo() + "-" + ContractType.valueOf(contractInfo.getContractType()).getDesc() + suffix;
        }
        // 下载文件
        OssConfig ossConfig = configs.getOssConfig();
        try (InputStream inputStream = ossManager.tryDownloadFile(Constants.HUAN_BEI, ossConfig.getHuanbeiBucketName(), contractInfo.getContractInfo())) {
            byte[] bytes = IOUtils.toByteArray(inputStream);
            OutputStream out = response.getOutputStream();
            response.reset();
            response.setContentType("application/octet-stream; charset=utf-8");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "utf-8"));
            out.write(bytes);
            out.flush();
        } catch (Exception e) {
            log.error("协议下载异常", e);
        }

    }

    /**
     * 生成短信回执
     *
     * @param batchNo the batch no
     */
    public void generateSmsReceipt(String batchNo) {
        SysUserBO userBO = UserContext.get();
        LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(batchNo);
        if (Objects.isNull(lawBatchInfo)) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        if (!LawBatchStatus.ENTRUSTED.name().equals(lawBatchInfo.getBatchStatus()) || lawBatchInfo.getSendSmsReceipt() != 0) {
            throw new CjjClientException(ResponseCode.SMS_RECEIPT_STATUS_ERROR.getCode(), ResponseCode.SMS_RECEIPT_STATUS_ERROR.getMsg());
        }
        LawBatchInfo updateLawBatchInfo = new LawBatchInfo();
        updateLawBatchInfo.setId(lawBatchInfo.getId());
        updateLawBatchInfo.setSendSmsReceipt(1);
        updateLawBatchInfo.setUpdatedBy(userBO.getRealName());
        lawBatchInfoDAO.updateByPrimaryKeySelective(updateLawBatchInfo);

        threadPoolTaskExecutor.execute(() -> {
            try{
                generateSmsReceiptEsign(lawBatchInfo, userBO.getRealName());
            }catch (Exception e){
                log.error("生成回执协议异常",e);
            }
        });
    }

    /**
     * 调用协议平台生成协议
     *
     * @param lawBatchInfo the law batch info
     * @param userName     the user name
     */
    public void generateSmsReceiptEsign(LawBatchInfo lawBatchInfo, String userName){

        ContractInfoExample contractInfoExample = new ContractInfoExample();
        contractInfoExample.createCriteria().andBatchNoEqualTo(lawBatchInfo.getBatchNo()).andContractTypeEqualTo(ContractType.DEBT_TO_SMS_RECEIPT_CONTRACT.name());
        List<ContractInfo> contractDbList = contractInfoDAO.selectByExample(contractInfoExample);
        Long id = null;
        if(CollectionUtils.isNotEmpty(contractDbList)) {
            ContractInfo contractInfo = contractDbList.get(0);
            if(contractInfo.getContractStatus().equals(ContractStatus.GENERATED.name())) {
                throw new CjjClientException(ResponseCode.CONTRACT_CREATE_ERROR.getCode(), ResponseCode.CONTRACT_CREATE_ERROR.getMsg());
            }else {
                id=contractInfo.getId();
            }

        }

        String batchNo = lawBatchInfo.getBatchNo();
        SmsRecordExample smsRecordExample = new SmsRecordExample();
        smsRecordExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andSmsStatusEqualTo(SmsStatus.SUCCESS.name())
                .andSmsTypeEqualTo(SmsType.SELL.name());
        List<SmsRecord> smsRecords = smsRecordDAO.selectByExample(smsRecordExample);
        if (CollectionUtils.isEmpty(smsRecords)) {
            return;
        }
        List<LawSmsReceiptExcelVo> lawSmsReceiptExcelVos = smsRecords.stream().map(smsRecordConverter::smsRecord2LawSmsReceiptExcelVo).collect(Collectors.toList());
        // 债权主体公司全称
        String transferSubject = lawBatchInfo.getTransferSubject();
        TransferSubjectConfig transferSubjectConfig = transferSubjectManager.getTransferSubjectConfigByTransferSubject(transferSubject);
        List<String[]> listcon = new ArrayList<>();
        String[] temp = new String[7];
        for (LawSmsReceiptExcelVo lawSmsReceiptExcelVo : lawSmsReceiptExcelVos) {
            lawSmsReceiptExcelVo.setTransferSubject(transferSubjectConfig.getName());
            temp = new String[7];
            temp[0] = lawSmsReceiptExcelVo.getOrderNo();
            temp[1] = transferSubjectConfig.getName();
            temp[2] = lawSmsReceiptExcelVo.getAssignedSubject();
            temp[3] = lawSmsReceiptExcelVo.getCusNam();
            temp[4] = lawSmsReceiptExcelVo.getPhone();
            temp[5] = DateUtils.format(lawSmsReceiptExcelVo.getSendAt(), DateUtils.DATE_FORMAT_19);
            temp[6] = lawSmsReceiptExcelVo.getSmsContent();
            listcon.add(temp);
        }

        ContractConfig contractConfig = configs.getContractConfig();
        String smsReceiptTemplate = contractConfig.getSmsReceiptTemplate();
        Map<String, String> params = new HashMap<>(2);
        String contractNo = generateContractNo(smsReceiptTemplate);
        params.put("contractNoNew",contractNo);
        String bizSerial = IdUtil.fastSimpleUUID();

        String debtTemplate = Constants.OSS_CONTRACT_TEMPLATE_PATH + Constants.LAW_CONTRACT_SMS_NAME;

        String debtTemplatePath = Constants.TMP_CONTRACT_FOLDER+IdUtil.fastSimpleUUID()+Constants.DOCX;

        String contractOSSPath = transWord(params,listcon,debtTemplate,debtTemplatePath);

        ContractInfo contractInfo = new ContractInfo();
        contractInfo.setBatchNo(batchNo);
        contractInfo.setCompanyCode(lawBatchInfo.getCompanyCode());
        contractInfo.setCompanyShortName(lawBatchInfo.getCompanyShortName());
        contractInfo.setTransferSubject(lawBatchInfo.getTransferSubject());
        contractInfo.setAssignedSubject(lawBatchInfo.getAssignedSubject());
        contractInfo.setContractNo(contractNo);
        contractInfo.setBizSerial(bizSerial);
        contractInfo.setContractType(ContractType.DEBT_TO_SMS_RECEIPT_CONTRACT.name());
        contractInfo.setContractInfo(contractOSSPath);
        contractInfo.setContractStatus(ContractStatus.GENERATED.name());
        // 文件名称:【202410-SHUHE】债转短信回执
        String contractTypeDesc = ContractType.DEBT_TO_SMS_RECEIPT_CONTRACT.getDesc();
        String fileName = Constants.CONTRACT_FILE_NAME.replaceAll("batchNo", batchNo)
                .replaceAll("contractTypeDesc", contractTypeDesc)
                + Constants.DOCX;
        contractInfo.setFileName(fileName);
        contractInfo.setContractTime(new Date());
        contractInfo.setCreatedBy(userName);
        contractInfo.setUpdatedBy(userName);
        if(id!=null){
            contractInfo.setId(id);
            contractInfoDAO.updateByPrimaryKeySelective(contractInfo);
        }else{
            contractInfoDAO.insertSelective(contractInfo);

        }



    }

    /**
     * 协议编号生成规则：协议模板编号+年月日时分秒+三位随机数字，如：FSZZXY20231101143455001
     *
     * @param templateCode the template code
     * @return the string
     */
    public String generateContractNo(String templateCode){
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(templateCode)
                .append(OldDateUtil.convert2Str(new Date(), OldDateUtil.YMDHMS))
                .append(RandomUtil.randomNumbers(3));
        return stringBuilder.toString();
    }

    /**
     * 初始化债转协议
     *
     * @param batchNo 批次号
     */
    public void initDebtContract(String batchNo) {
        // 读取批次
        LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(batchNo);
        if (lawBatchInfo == null) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        // 业务模式
        LawMode lawMode = LawMode.getByCode(lawBatchInfo.getLawsuitMode());
        if (lawMode == null) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_LAW_MODE_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_LAW_MODE_NOT_EXIST_ERROR.getMsg());
        }
        // 协议
        if (LawMode.DEBT_FOR_DEBT.equals(lawMode)||LawMode.DEBT_FOR_ARB.equals(lawMode)) {
            // 债转诉讼:写入协议
            this.initDebtContract(lawBatchInfo);
        }
    }
}
