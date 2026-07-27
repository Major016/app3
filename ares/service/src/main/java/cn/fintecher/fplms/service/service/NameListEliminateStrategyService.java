package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.ChannelType;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.StrategyEliminateType;
import cn.fintecher.fplms.common.model.UploadFile;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.*;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.listener.NameListListener;
import cn.fintecher.fplms.service.model.ListEliminateTemplate;
import cn.fintecher.fplms.service.model.NameListEliminateModel;
import cn.fintecher.fplms.service.model.request.NameListEliminateStrategyRequest;
import cn.fintecher.fplms.service.model.request.NameListEliminateStrategySearchRequest;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.NameListEliminateStrategyLogRepository;
import cn.fintecher.fplms.service.repository.NameListEliminateStrategyRepository;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.util.DateUtils;
import com.google.common.reflect.TypeToken;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.entity.ContentType;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.lang.reflect.Type;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/11/26 9:42
 */
@Service("nameListEliminateStrategyService")
@Transactional(rollbackFor = Exception.class)
public class NameListEliminateStrategyService extends TextService{

    private static final Logger logger = LoggerFactory.getLogger(NameListEliminateStrategyService.class);

    @Autowired
    private NameListEliminateStrategyRepository nameListEliminateStrategyRepository;

    @Autowired
    private NameListEliminateStrategyLogRepository nameListEliminateStrategyLogRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    ModelMapper modelMapper;

    @Autowired
    private UploadFileService uploadFileService;

    @Autowired
    private NameListListener nameListListener;

    @Value("${file.base.url}")
    private String baseUrl;

    /**
     * 查询名单剔除
     *
     * @param nameListEliminateStrategySearchRequest
     * @param userModel
     * @param pageable
     * @return
     */
    public Page<NameListEliminateStrategyResponse> getNameListEliminateStrategyList(NameListEliminateStrategySearchRequest nameListEliminateStrategySearchRequest,
                                                                                    UserModel userModel, Pageable pageable) {
        BooleanBuilder booleanBuilder = nameListEliminateStrategySearchRequest.generateQueryBuilder();
        Page<NameListEliminateStrategy> strategyPage = nameListEliminateStrategyRepository.findAll(booleanBuilder, pageable);
        Type listType = new TypeToken<List<NameListEliminateStrategyResponse>>() {
        }.getType();
        List<NameListEliminateStrategyResponse> strategyResponses = modelMapper.map(strategyPage.getContent(), listType);
        return new PageImpl<>(strategyResponses, strategyPage.getPageable(), strategyPage.getTotalElements());
    }

    /**
     * 保存名单剔除策略
     *
     * @param request
     * @param userModel
     */
    public void saveNameListEliminateStrategy(NameListEliminateStrategyRequest request, UserModel userModel) {
    }

    /**
     * 查询出一条名单剔除策略，用作查看或编辑
     *
     * @param id
     * @param userModel
     * @return
     */
    public NameListEliminateStrategyResponse findNameListEliminateStrategyById(Long id, UserModel userModel) {
        Optional<NameListEliminateStrategyLog> byId = nameListEliminateStrategyLogRepository.findById(id);
        NameListEliminateStrategyResponse nameListEliminateStrategyResponse = new NameListEliminateStrategyResponse();
        if (byId.isPresent()) {
            Optional<NameListEliminateStrategy> nameListEliminateStrategyOption = nameListEliminateStrategyRepository.findById(byId.get().getStrategyId());
            if (!nameListEliminateStrategyOption.isPresent()) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "名单剔除策略不存在，请检查");
            }
            NameListEliminateStrategy nameListEliminateStrategy = nameListEliminateStrategyOption.get();
            MyBeanUtils.copyProperties(nameListEliminateStrategy, nameListEliminateStrategyResponse);
            nameListEliminateStrategyResponse.setChannelJson(byId.get().getChannelJson());
            nameListEliminateStrategyResponse.setRemark(byId.get().getRemark());
            nameListEliminateStrategyResponse.setStrategyState(byId.get().getStrategyState());
        } else {
            Optional<NameListEliminateStrategy> nameListEliminateStrategyOption = nameListEliminateStrategyRepository.findById(id);
            if (!nameListEliminateStrategyOption.isPresent()) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "名单剔除策略不存在，请检查");
            }
            NameListEliminateStrategy nameListEliminateStrategy = nameListEliminateStrategyOption.get();
            MyBeanUtils.copyProperties(nameListEliminateStrategy, nameListEliminateStrategyResponse);
        }
        nameListEliminateStrategyResponse.setApprovalOpinion(null);
        return nameListEliminateStrategyResponse;
    }

    /**
     * 查询名单剔除策略修改日志
     *
     * @param strategyId
     * @param userModel
     * @param pageable
     * @return
     */
    public Page<NameListEliminateStrategyLogResponse> getNameListEliminateStrategyLogList(Long strategyId, UserModel userModel, Pageable pageable) {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QNameListEliminateStrategyLog qNameListEliminateStrategyLog = QNameListEliminateStrategyLog.nameListEliminateStrategyLog;
        if (Objects.nonNull(strategyId)) {
            booleanBuilder.and(qNameListEliminateStrategyLog.strategyId.eq(strategyId));
        }
        booleanBuilder.and(qNameListEliminateStrategyLog.applyStatus.eq(ApplyStatus.PASS));
        Sort sort = new Sort(Sort.Direction.DESC, "createTime");
        Pageable pageableNew = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        Page<NameListEliminateStrategyLog> strategyLogPage = nameListEliminateStrategyLogRepository.findAll(booleanBuilder, pageableNew);
        Type listType = new TypeToken<List<NameListEliminateStrategyLogResponse>>() {
        }.getType();
        List<NameListEliminateStrategyLogResponse> strategyLogResponses = modelMapper.map(strategyLogPage.getContent(), listType);
        return new PageImpl<>(strategyLogResponses, strategyLogPage.getPageable(), strategyLogPage.getTotalElements());
    }

    /**
     * 根据账户号查询账户信息
     *
     * @param caseNumber 账户号
     * @return
     */
    public NameListCaseResponse findCaseInfoByCaseNumber(String caseNumber) {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QCaseInfo.caseInfo.caseNumber.eq(caseNumber));
        Optional<CaseInfo> optional = caseInfoRepository.findOne(booleanBuilder);
        if (optional.isPresent()) {
            NameListCaseResponse nameListCaseResponse = new NameListCaseResponse();
            MyBeanUtils.copyPropertiesIgnoreNull(optional.get(), nameListCaseResponse);
//            nameListCaseResponse.setPersonalName(optional.get().getPersonal().getPersonalName());
            return nameListCaseResponse;
        } else {
            return null;
        }
    }

    /**
     * 根据客户号查询账户信息集合
     *
     * @param customerNo 客户号
     * @return
     */
    public List<NameListCaseResponse> findCaseInfoByCustomerNo(String customerNo) {
        List<NameListCaseResponse> nameListCaseResponseList = new ArrayList<>();
//        Iterable<CaseInfo> allCaseInfo = caseInfoRepository.findAll(QCaseInfo.caseInfo.personalNo.eq(customerNo));
//        if (!IterableUtils.isEmpty(allCaseInfo)) {
//            allCaseInfo.forEach(e -> {
//                NameListCaseResponse nameListCaseResponse = new NameListCaseResponse();
//                MyBeanUtils.copyPropertiesIgnoreNull(e, nameListCaseResponse);
////                nameListCaseResponse.setPersonalName(e.getPersonal().getPersonalName());
//                nameListCaseResponseList.add(nameListCaseResponse);
//            });
//        }
        return nameListCaseResponseList;
    }

    /**
     * 名单剔除-上传名单剔除
     *
     * @param fileId
     * @param userModel
     */
    public BatchAdjustResponse importNameListEliminate(Long fileId, UserModel userModel) {
        BatchAdjustResponse batchAdjustResponse = checkNameListFile(fileId);
        if(batchAdjustResponse != null){
            return batchAdjustResponse;
        }
        if (Objects.nonNull(fileId)) {
            try (InputStream inputStream = new ByteArrayInputStream(this.returnFile(fileId))) {
                ExcelReaderUtils excelUtils = new ExcelReaderUtils();
                List<List<ExcelDataObject>> allByExcel = excelUtils.getSheet(inputStream);
                List<String> caseNumberList = new ArrayList<>();
                List<NameListEliminateCaseNumberResponse> responseList = new ArrayList<>();
                Type listTypeCustomer = new TypeToken<List<NameListEliminateCustomerResponse>>() {
                }.getType();
                Type listTypeAccount = new TypeToken<List<NameListEliminateAccountResponse>>() {
                }.getType();
                allByExcel.forEach(e -> {
                    if (StringUtils.isNotBlank(e.get(2).getCellData())
                            && StringUtils.isNotBlank(e.get(3).getCellData())
                            && StringUtils.isNotBlank(e.get(4).getCellData())) {
                        caseNumberList.add(e.get(2).getCellData());
                        NameListEliminateCaseNumberResponse response = new NameListEliminateCaseNumberResponse();
                        response.setCaseNumber(e.get(2).getCellData());
                        response.setRemark(e.get(5).getCellData());
                        response.setChannelType((ChannelType) EnumUtil.getEnumByString("ChannelType", e.get(3).getCellData()));
                        try {
                            response.setEffectiveTime(ZwDateUtil.getEndOfDay(DateUtils.parseDate(e.get(4).getCellData())));
                        } catch (ParseException e1) {
                            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "文件内容错误！");
                        }
                        for (StrategyEliminateType type : StrategyEliminateType.values()) {
                            if(type.getValue().equals(e.get(6).getCellData().trim())){
                                response.setStrategyEliminateType(type.name());
                                break;
                            }
                        }
                        responseList.add(response);
                    } else {
                        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "账户号，剔除渠道，有效期不能为空");
                    }
                });
            } catch (Exception e) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "文件内容错误！");
            }
        }
        return batchAdjustResponse;
    }

    public BatchAdjustResponse checkNameListFile(Long fileId){
        BatchAdjustResponse response = null;
        try {
            File uploadFile = uploadFileService.findOneFileById(fileId);
            EasyExcel.read(uploadFile, NameListEliminateModel.class, nameListListener).sheet().headRowNumber(2).doRead();
            //存在错误
            if (!NameListListener.errors.isEmpty()) {
                response = new BatchAdjustResponse();
//                UploadFile file = generateTxtFile(NameListListener.errors, String.valueOf(new Date().getTime()));
                UploadFile file = generateTxtFile(NameListListener.errors, String.valueOf(System.currentTimeMillis()));

                response.setIsSuccess(CommonFlag.NO);
                response.setUrl(file.getUrl());
            }
        } catch (Exception e) {
            logger.error(e.getMessage());
        } finally {
            NameListListener.errors.clear();
        }
        return response;
    }

    /**
     * 通过文件id获取文件流
     *
     * @param fileId
     * @return
     */
    public byte[] returnFile(Long fileId) {
        File file = uploadFileService.findOneFileById(fileId);
        byte[] result = null;
        try {
            FileInputStream fis = new FileInputStream(file);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] b = new byte[1024];
            int n;
            while ((n = fis.read(b)) != -1) {
                bos.write(b, 0, n);
            }
            fis.close();
            bos.close();
            result = bos.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 名单剔除-下载剔除模板
     *
     */
    public String downLoadNameListEliminateTemplate() {
        String filePath = FileUtils.getTempDirectoryPath().concat("名单剔除模板".concat(".xlsx"));
        ExportUtil.export(filePath, "名单剔除模板", 0, 0, new ArrayList<>(), ListEliminateTemplate.class);
        File file = new File(filePath);
        try (FileInputStream fileInputStream = new FileInputStream(filePath)) {
            MultipartFile multipartFile = new MockMultipartFile(file.getName(), file.getName(), ContentType.APPLICATION_OCTET_STREAM.toString(), fileInputStream);
            UploadFile uploadFile = uploadFileService.fileUpload(multipartFile);
            return baseUrl + "/" + uploadFile.getId();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        return null;
    }
}
