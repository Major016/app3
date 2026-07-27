package cn.caijiajia.aresplus.application.service.notary;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.utils.PriceFormatUtils;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.domain.vo.NotaryInfoVo;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.NotaryRepayQueryDTO;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.FileTypeEnum;
import cn.caijiajia.aresplus.dto.enums.NotaryStatusEnum;
import cn.caijiajia.aresplus.dto.enums.StageEnum;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.notary.NotaryFileInfoReq;
import cn.caijiajia.aresplus.dto.req.notary.NotaryMaterialAppendReq;
import cn.caijiajia.aresplus.dto.req.notary.QueryNotaryListRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.notary.*;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectionchannel.dto.resp.repay.RepayPageResp;
import cn.caijiajia.collectionchannel.dto.vo.Repay.RepayVO;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@Slf4j
public class NotaryManageService {


    @Autowired
    private PlcNotaryInfoMapper plcNotaryInfoMapper;

    @Autowired
    private PlcNotaryTimelineMapper plcNotaryTimelineMapper;

    @Autowired
    private PlcNotaryRepayPlantMapper plcNotaryRepayPlantMapper;

    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Autowired
    private CollectionChannelFeignClient collectionChannelFeignClient;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PlcNotaryFileInfoMapper plcNotaryFileInfoMapper;

    @Autowired
    private OssService ossService;

    @Autowired
    private NotaryApiService notaryApiService;

    @Value("${aresplus.person.excel.file.bucketName}")
    private String bucketName;
    @Autowired
    private NotaryTimelineService notaryTimelineService;

    @Autowired
    private NotaryService notaryService;

    @Autowired
    private Configs configs;

    @Autowired
    private PlcSystemLoginLogMapper plcSystemLoginLogMapper;
    public static final List<String> replenishStatusList = Lists.newArrayList(
            NotaryStatusEnum.TO_BE_VERIFIED.getCode(),//待核查
            NotaryStatusEnum.EXECUTE_THE_PENDING_TESTIMONY.getCode(),//执行待出证
            NotaryStatusEnum.AWAIT_CHECK_OBJECTION.getCode(),//待核查异议
            NotaryStatusEnum.EXECUTION_HAS_BEEN_CERTIFIED.getCode());//执行已出证

    public PageResponse reconContract(QueryNotaryListRequest req) {
        String caseNumber = req.getCaseNumber();
        String orderNo = req.getOrderNo();
        String busId = req.getBusId();
        Date applyStartAt = req.getApplyStartAt();
        Date applyEndAt = req.getApplyEndAt();
        Date executeStartAt = req.getExecuteStartAt();
        Date executeEndAt = req.getExecuteEndAt();
        Page<Object> Page = PageHelper.startPage(req.getPage(), req.getSize());
        List<NotaryInfoVo> notaryInfoVoList = plcNotaryInfoMapper.selectReconContract(
                caseNumber, orderNo, busId, applyStartAt, applyEndAt, executeStartAt, executeEndAt);
        Type type = new TypeToken<List<QueryNotaryListResponse>>() {
        }.getType();
        List<QueryNotaryListResponse> res = modelMapper.map(notaryInfoVoList, type);
        return PageResponse.of(res, Page.getTotal(), Page.getPageSize());
    }

    public List<NotaryStatusResponse> queryContractByOrderNo(String businessNo) {
        //查询订单号
        PlcNotaryInfo plcNotaryInfo = plcNotaryInfoMapper.selectByBusNo(businessNo);
        if (Objects.isNull(plcNotaryInfo)) {
            throw new CjjClientException(ErrorResponseConstant.NOTARY_INFO_NOT_EXISTS_ERROR_CODE,
                    ErrorResponseConstant.NOTARY_INFO_NOT_EXISTS_ERROR_MSG);
        }
        SignStatusQueryResponse signStatusQueryResponse = notaryApiService.signStatusQuery(plcNotaryInfo.getApplyBusId());
        if (Objects.isNull(signStatusQueryResponse) || !StringUtils.equals(signStatusQueryResponse.getCode(), Constants.SUCCESS_CODE)) {
            throw new CjjClientException(ErrorResponseConstant.NOTARY_QUERY_STATUS_ERROR_CODE,
                    ErrorResponseConstant.NOTARY_QUERY_STATUS_ERROR_MSG);
        }
        List<SignStatusQueryResponse.StatusInfo> statusInfoList = signStatusQueryResponse.getStatusInfoList();
        Type type = new TypeToken<List<SignStatusQueryResponse.StatusInfo>>() {
        }.getType();
        List<NotaryStatusResponse> res = modelMapper.map(statusInfoList, type);
        return res;
    }

    public PageResponse queryRepayInfoList(String businessNo, UserModel userModel, Integer pageNum, Integer pageSize) {
        //查询订单号
        PlcNotaryInfo plcNotaryInfo = plcNotaryInfoMapper.selectByBusNo(businessNo);
        if (Objects.isNull(plcNotaryInfo)) {
            throw new CjjClientException(ErrorResponseConstant.NOTARY_INFO_NOT_EXISTS_ERROR_CODE,
                    ErrorResponseConstant.NOTARY_INFO_NOT_EXISTS_ERROR_MSG);
        }
        //查询uid
        CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(plcNotaryInfo.getCaseNumber());
        if (Objects.isNull(caseInfo)) {
            throw new CjjClientException(ErrorResponseConstant.NOTARY_CASE_NOT_EXISTS_ERROR_CODE,
                    ErrorResponseConstant.NOTARY_CASE_NOT_EXISTS_ERROR_MSG);
        }
        //查询成功还款金额
        RepayPageResp repayPageResp = collectionChannelFeignClient.getRepayList(caseInfo.getUid(),
                plcNotaryInfo.getOrderNo(),
                Lists.newArrayList(Constants.SUCCESS, Constants.PART_SUCCESS),
                DateUtils.convert2Str(DateUtils.getTimeAtStartOfDay(plcNotaryInfo.getApplyAt()), DateUtils.YMDHMS2),
                DateUtils.convert2Str(new Date(), DateUtils.YMDHMS2),
                pageNum,
                pageSize,
                caseInfo.getTenantCode());
        List<RepayVO> data = repayPageResp.getData();
        if (CollectionUtils.isEmpty(data)) {
            return PageResponse.empty();
        }
        List<RePayInfoResponse> res = Lists.newArrayList();
        data.forEach(v -> {
            RePayInfoResponse rePayInfoResponse = new RePayInfoResponse();
            rePayInfoResponse.setRepayDate(v.getCreateAt());
            rePayInfoResponse.setRepayUpdateDate(v.getUpdateAt());
            rePayInfoResponse.setRepayAmount(v.getRepayAmount());
            rePayInfoResponse.setSuccessAmount(v.getRepaySuccessAmount());
            rePayInfoResponse.setRepayFailureAmount(v.getRepayFailureAmount());
            rePayInfoResponse.setRepayType(v.getRepayWay());
            rePayInfoResponse.setRepayId(v.getRepayApplyNo());
            res.add(rePayInfoResponse);
        });
        return PageResponse.of(res, repayPageResp.getTotal(), repayPageResp.getPageSize());
    }

    public List<FileInfoResponse> queryFileInfoList(String businessNo) {
        List<PlcNotaryFileInfo> fileInfoList = plcNotaryFileInfoMapper.selectByBusinessNo(businessNo);
        Type type = new TypeToken<List<FileInfoResponse>>() {
        }.getType();
        List<FileInfoResponse> res = modelMapper.map(fileInfoList, type);
        res.forEach(v -> {
            v.setType(FilenameUtils.getExtension(v.getFilePath()));
            v.setFilePath(null);
        });
        return res;
    }


    public void queryFileInfo(NotaryFileInfoReq req, HttpServletResponse response) {
        PlcNotaryFileInfo plcNotaryFileInfo = plcNotaryFileInfoMapper.selectByPrimaryKey(req.getId());
        log.info("NotaryFileInfoReq:{}",req);
        PlcNotaryInfo plcNotaryInfo = plcNotaryInfoMapper.selectByBusNo(plcNotaryFileInfo.getBusinessNo());

        PlcSystemLoginLog plcSystemLoginLog = new PlcSystemLoginLog();
        plcSystemLoginLog.setClientIp(req.getIp());
        plcSystemLoginLog.setLoginStatus("0");
        plcSystemLoginLog.setFailureReason("查看:"+plcNotaryInfo.getCaseNumber()+"赋强公证信息:"+plcNotaryFileInfo.getFileName()+",id:"+req.getId());
        plcSystemLoginLog.setField(req.getId().toString());
        plcSystemLoginLog.setOperator(req.getName());
        plcSystemLoginLog.setOperateTime(new Date());
        plcSystemLoginLog.setRemark("赋强公证协议查看");
        plcSystemLoginLog.setCreatedAt(new Date());
        plcSystemLoginLog.setUpdatedAt(new Date());
        plcSystemLoginLog.setCaseNumber(plcNotaryInfo.getCaseNumber());

        plcSystemLoginLogMapper.insert(plcSystemLoginLog);

        String filePath = plcNotaryFileInfo.getFilePath();
        String fileBucket = plcNotaryFileInfo.getFileBucket();
        try {
            InputStream inputStream = ossService.downloadFile(fileBucket, filePath);
            OutputStream out = response.getOutputStream();
            byte[] bytes = IOUtils.toByteArray(inputStream);
            response.reset();
            out.write(bytes);
            out.flush();
            out.close();
            inputStream.close();
        } catch (IOException e) {
            throw new CjjClientException(ErrorResponseConstant.NOTARY_FILE_PREVIEW_ERROR_CODE,
                    ErrorResponseConstant.NOTARY_FILE_PREVIEW_ERROR_MSG);
        }
    }


    public void queryFileInfo(Long id, HttpServletResponse response) {
        PlcNotaryFileInfo plcNotaryFileInfo = plcNotaryFileInfoMapper.selectByPrimaryKey(id);
        String filePath = plcNotaryFileInfo.getFilePath();
        String fileBucket = plcNotaryFileInfo.getFileBucket();
        try {
            InputStream inputStream = ossService.downloadFile(fileBucket, filePath);
            OutputStream out = response.getOutputStream();
            byte[] bytes = IOUtils.toByteArray(inputStream);
            response.reset();
            out.write(bytes);
            out.flush();
            out.close();
            inputStream.close();
        } catch (IOException e) {
            throw new CjjClientException(ErrorResponseConstant.NOTARY_FILE_PREVIEW_ERROR_CODE,
                    ErrorResponseConstant.NOTARY_FILE_PREVIEW_ERROR_MSG);
        }
    }



    public void replenishFileInfo(MultipartFile file, String businessNo, UserModel userModel){
        //校验是否可以补传
        PlcNotaryInfo plcNotaryInfo = plcNotaryInfoMapper.selectByBusNo(businessNo);
        if (Objects.isNull(plcNotaryInfo)) {
            throw new CjjClientException(ErrorResponseConstant.NOTARY_IS_NOT_EXISTS_ERROR_CODE,
                    ErrorResponseConstant.NOTARY_IS_NOT_EXISTS_ERROR_MSG);
        }
        if (!replenishStatusList.contains(plcNotaryInfo.getStatus())) {
            throw new CjjClientException(ErrorResponseConstant.NOTARY_INFO_STATUS_ERROR_CODE,
                    ErrorResponseConstant.NOTARY_INFO_STATUS_ERROR_MSG);
        }
        try {
            // 上传文件到供应商
            File tempFile = new File(file.getOriginalFilename());
            FileUtils.copyInputStreamToFile(file.getInputStream(), tempFile);
            NotaryFileUrlResponse notaryFileUrlResponse = notaryApiService.queryFileUrl(tempFile);
            if (Objects.isNull(notaryFileUrlResponse) ||
                    !StringUtils.equals(notaryFileUrlResponse.getCode(), Constants.SUCCESS_CODE)) {
                throw new CjjClientException(ErrorResponseConstant.NOTARY_FILE_UPLOAD_ERROR_CODE,
                        ErrorResponseConstant.NOTARY_FILE_UPLOAD_ERROR_MSG);
            }
            String uploadUrl = notaryFileUrlResponse.getUploadUrl();
            byte[] bytes = NotaryApiService.encryptMD5(FileUtils.readFileToByteArray(new File(notaryFileUrlResponse.getZipPath())));
            String contentMd5 = Base64.getEncoder().encodeToString(bytes);
            NotaryUploadFileResponse notaryModel = notaryApiService.uploadFile(uploadUrl, contentMd5, notaryFileUrlResponse.getZipPath());
            if (Objects.isNull(notaryModel) || !StringUtils.equals(notaryModel.getCode(), Constants.SUCCESS_CODE)) {
                throw new CjjClientException(ErrorResponseConstant.NOTARY_FILE_UPLOAD_ERROR_CODE,
                        ErrorResponseConstant.NOTARY_FILE_UPLOAD_ERROR_MSG);
            }
            // 关联补充执⾏证书材料
            String fileId = notaryModel.getFileId();
            if (StringUtils.isBlank(fileId)) {
                throw new CjjClientException(ErrorResponseConstant.NOTARY_FILE_UPLOAD_ERROR_CODE,
                        ErrorResponseConstant.NOTARY_FILE_UPLOAD_ERROR_MSG);
            }
            NotaryMaterialAppendReq req = new NotaryMaterialAppendReq();
            req.setBusId(plcNotaryInfo.getExecuteBusId());
            req.setFileIdList(Collections.singletonList(fileId));
            NotaryModel resp = notaryApiService.notaryMaterialAppend(req);
            if (Objects.isNull(resp) || !StringUtils.equals(resp.getCode(), Constants.SUCCESS_CODE)) {
                throw new CjjClientException(ErrorResponseConstant.NOTARY_FILE_UPLOAD_ERROR_CODE,
                        ErrorResponseConstant.NOTARY_FILE_UPLOAD_ERROR_MSG);
            }
            //上传文件
            String fileName = UUID.randomUUID() + Constants.POINT + FilenameUtils.getExtension(file.getOriginalFilename());
            ossService.uploadFile(bucketName, Constants.SUYUAN_FOLDER_NAME, fileName, file.getInputStream(), file.getContentType());
            PlcNotaryFileInfo plcNotaryFileInfo = new PlcNotaryFileInfo();
            plcNotaryFileInfo.setBusinessNo(businessNo);
            plcNotaryFileInfo.setStage(StageEnum.EXECUTE.getCode());
            plcNotaryFileInfo.setFileType(FileTypeEnum.OTHER.getCode());
            plcNotaryFileInfo.setFileName(file.getOriginalFilename());
            plcNotaryFileInfo.setFileBucket(bucketName);
            plcNotaryFileInfo.setFilePath(Constants.SUYUAN_FOLDER_NAME + File.separator + fileName);
            plcNotaryFileInfo.setFileId(notaryFileUrlResponse.getFileId());
            plcNotaryFileInfoMapper.insertSelective(plcNotaryFileInfo);
            notaryTimelineService.insertTimeLine(plcNotaryInfo.getBusinessNo(),
                    Constants.NotaryTimeLineEvent.REPLENISH_FILE,Constants.NotaryTimeLineMsg.REPLENISH_FILE,Constants.NO, userModel.getUserId());
        }catch (IOException e){
            log.error("公证文件补传失败 businessNo：{}", businessNo, e);
            throw new CjjClientException(ErrorResponseConstant.NOTARY_FILE_UPLOAD_ERROR_CODE,
                    ErrorResponseConstant.NOTARY_FILE_UPLOAD_ERROR_MSG);
        }
    }

    public List<QueryRepayPlanResponse> queryRepayPlan(String businessNo, String orderNo) {
        PlcNotaryRepayPlantExample repayPlantExample = new PlcNotaryRepayPlantExample();
        repayPlantExample.setOrderByClause("serial_no asc");
        repayPlantExample.createCriteria().andBusinessNoEqualTo(businessNo).andOrderNoEqualTo(orderNo);
        List<PlcNotaryRepayPlant> repayPlants = plcNotaryRepayPlantMapper.selectByExample(repayPlantExample);
        Type type = new TypeToken<List<QueryRepayPlanResponse>>() {
        }.getType();
        List<QueryRepayPlanResponse> res = modelMapper.map(repayPlants, type);
        return res;
    }

    public CommonResult sendSms(String businessNo, UserModel userModel) {
        PlcNotaryInfo plcNotaryInfo = plcNotaryInfoMapper.selectByBusNo(businessNo);
        if (Objects.isNull(plcNotaryInfo)) {
            throw new CjjClientException(ErrorResponseConstant.NOTARY_IS_NOT_EXISTS_ERROR_CODE,
                    ErrorResponseConstant.NOTARY_IS_NOT_EXISTS_ERROR_MSG);
        }
        if (!StringUtils.equals(NotaryStatusEnum.APPLY_NOT_COMPLETED.getCode(), plcNotaryInfo.getStatus())) {
            throw new CjjClientException(ErrorResponseConstant.NOTARY_INFO_SMS_SEND_STATUS_ERROR_CODE,
                    ErrorResponseConstant.NOTARY_INFO_SMS_SEND_STATUS_ERROR_MSG);
        }
        //补发短信
        NotaryModel notaryModel = notaryApiService.notarySms(plcNotaryInfo.getApplyBusId());
        if (Objects.isNull(notaryModel) || !StringUtils.equals(notaryModel.getCode(), Constants.SUCCESS_CODE)) {
            throw new CjjClientException(ErrorResponseConstant.NOTARY_SMS_SEND_ERROR_CODE,
                    ErrorResponseConstant.NOTARY_SMS_SEND_ERROR_MSG);
        }
        notaryTimelineService.insertTimeLine(plcNotaryInfo.getBusinessNo(),
                Constants.NotaryTimeLineEvent.NOTARY_SMS_SEND,Constants.NotaryTimeLineMsg.NOTARY_SMS_SEND,Constants.NO, userModel.getUserId());
        return CommonResultUtil.success(Constants.NOTARY_SMS_SEND_SUCCESS);
    }

    public QueryRepayInfoResponse queryRepayInfo(String busId) {
        QueryRepayInfoResponse res = new QueryRepayInfoResponse();
        PlcNotaryInfo plcNotaryInfo = plcNotaryInfoMapper.selectByExecuteBusId(busId);
        if (Objects.isNull(plcNotaryInfo)) {
            res.setCode(ErrorResponseConstant.NOTARY_INFO_NOT_EXISTS_ERROR_CODE);
            res.setMsg(ErrorResponseConstant.NOTARY_INFO_NOT_EXISTS_ERROR_MSG);
            return res;
        }
        //查询uid
        CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(plcNotaryInfo.getCaseNumber());
        if (Objects.isNull(caseInfo)) {
            res.setCode(ErrorResponseConstant.NOTARY_CASE_NOT_EXISTS_ERROR_CODE);
            res.setMsg(ErrorResponseConstant.NOTARY_CASE_NOT_EXISTS_ERROR_MSG);
            return res;
        }
        TnqBillRespFeignV2 billInfo = notaryService.getBillInfo(Lists.newArrayList(plcNotaryInfo.getOrderNo()),caseInfo.getTenantCode());
        if (billInfo == null) {
            log.info("tnqBillRespFeignV2 is null,busId:{}", busId);
            res.setCode(ErrorResponseConstant.NOTARY_QUERY_BILL_ERROR_CODE);
            res.setMsg(ErrorResponseConstant.NOTARY_QUERY_BILL_ERROR_MSG);
            return res;
        }
        List<LoanInfoNewItemFeignV2> loanInfoNewItemFeignV2List = billInfo.getLoanList();
        if (CollectionUtils.isEmpty(loanInfoNewItemFeignV2List)) {
            log.info("loanInfoNewItemFeignV2List is empty,busId:{}", busId);
            res.setCode(ErrorResponseConstant.NOTARY_QUERY_BILL_ERROR_CODE);
            res.setMsg(ErrorResponseConstant.NOTARY_QUERY_BILL_ERROR_MSG);
            return res;
        }
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = loanInfoNewItemFeignV2List.get(0);
        QueryRepayInfoResponse.DateInfo dateInfo = new QueryRepayInfoResponse.DateInfo();
        dateInfo.setBusId(busId);//执行证书业务ID
        dateInfo.setOverdueTime(loanInfoNewItemFeignV2.getOverDueDate());//逾期日期
        dateInfo.setAccountReceivableAge(loanInfoNewItemFeignV2.getOverDueDays());//账龄（单位：天）逾期天数
        dateInfo.setOverduePhase(loanInfoNewItemFeignV2.getExceedStatus());//逾期阶段
        dateInfo.setName(caseInfo.getCustomerName());//借款人姓名
        dateInfo.setIouId(loanInfoNewItemFeignV2.getBillNo());//借据号
        dateInfo.setIousStatus(String.format(StageOrderStatus.valueOf(loanInfoNewItemFeignV2.getLendStatus()).getDescribe(),
                loanInfoNewItemFeignV2.getOverDueDays()));//借据账单状态（不做定义，如实传参）
        dateInfo.setIousTime(loanInfoNewItemFeignV2.getUpdatedAt());//账单更新日期
        dateInfo.setBjye(getuPrincipal(loanInfoNewItemFeignV2));//剩余本金（清贷本金，即查询当前的借款本金余额）
        List<QueryRepayInfoResponse.RepaymentStatus> repaymentStatusList = Lists.newArrayList();
        dateInfo.setRepaymentStatus(repaymentStatusList);
        res.setData(dateInfo);
        List<RepayVO> repayVOList = Lists.newArrayList();
        NotaryRepayQueryDTO repayCount = configs.getNotaryQueryRepayCount();
        Integer queryCount = repayCount.getQueryCount();
        Integer pageSize = repayCount.getPageSize();
        for (int pageNum = 1; pageNum <= queryCount; pageNum++) {
            RepayPageResp repayPageResp = collectionChannelFeignClient.getRepayList(caseInfo.getUid(),
                    plcNotaryInfo.getOrderNo(),
                    Lists.newArrayList(Constants.SUCCESS, Constants.PART_SUCCESS),
                    DateUtils.convert2Str(plcNotaryInfo.getExecuteAt(), DateUtils.YMDHMS2),
                    DateUtils.convert2Str(new Date(), DateUtils.YMDHMS2),
                    pageNum,
                    pageSize,
                    caseInfo.getTenantCode());
            List<RepayVO> data = repayPageResp.getData();
            if (CollectionUtils.isEmpty(data)) {
                break;
            }
            repayVOList.addAll(data);
        }
        repayVOList.forEach(v -> {
            QueryRepayInfoResponse.RepaymentStatus repaymentStatus = new QueryRepayInfoResponse.RepaymentStatus();
            repaymentStatus.setHkTime(v.getCreateAt());//还款时间
            repaymentStatus.setRzTime(v.getUpdateAt());//入账时间
            repaymentStatus.setHkje(v.getRepayAmount());//交易金额
            repaymentStatus.setHklx(v.getRepayWay());//交易类型
            repaymentStatus.setHkms(v.getStatusDesc());//交易描述（不做定义，如实传参）
            repaymentStatusList.add(repaymentStatus);
        });
        return res;
    }

    private BigDecimal getuPrincipal(LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2) {
        // 本金
        AtomicInteger unpaidPrincipal = new AtomicInteger(0);
        Optional.ofNullable(loanInfoNewItemFeignV2.getTermList())
                .ifPresent(termList -> {
                    termList.forEach(term -> {
                        Optional.ofNullable(term.getBnpList()).ifPresent(bnpList -> {
                            bnpList.stream()
                                    .filter(bnp -> StringUtils.equals(bnp.getBnpType(), BnpTypeEnum.PRINCIPAL.getBnpType()))
                                    .forEach(bnp -> {
                                        unpaidPrincipal.updateAndGet(v1 -> v1 + bnp.getUnpaidAmt());
                                    });
                        });
                    });
                });
        return PriceFormatUtils.transformRmb(unpaidPrincipal.get());
    }


    public String queryFileInfoUrl(Long id) {
        PlcNotaryFileInfo plcNotaryFileInfo = plcNotaryFileInfoMapper.selectByPrimaryKey(id);
        String filePath = plcNotaryFileInfo.getFilePath();
        String fileBucket = plcNotaryFileInfo.getFileBucket();
        String fileUrl = ossService.generateUrl(fileBucket, filePath, DateUtils.addDays(new Date(), 1));
        log.info("转之后的链接：{}", fileUrl);
        return fileUrl;
    }


    public void notaryApplyCancel(String busId) {
        notaryApiService.notaryServiceCancel(busId);
    }
}
