package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.CustomFollowMode;
import cn.fintecher.fplms.common.enums.CustomFollowState;
import cn.fintecher.fplms.common.enums.CustomFollowType;
import cn.fintecher.fplms.common.model.UploadFile;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.ExcelDataObject;
import cn.fintecher.fplms.common.utils.ExcelReaderUtils;
import cn.fintecher.fplms.common.utils.ExportUtil;
import cn.fintecher.fplms.entity.domain.PlcCollectionAccount;
import cn.fintecher.fplms.service.model.CustomFollowDetail;
import cn.fintecher.fplms.service.model.FollowInTemplate;
import cn.fintecher.fplms.service.model.FollowOutTemplate;
import cn.fintecher.fplms.service.model.request.CustomFollowRequest;
import cn.fintecher.fplms.service.model.request.IdRequest;
import cn.fintecher.fplms.service.model.response.CustomFollowResponse;
import cn.fintecher.fplms.service.repository.PlcCollectionAccountRepository;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.entity.ContentType;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.lang.reflect.Type;
import java.util.*;

/**
 * @Description: 自定义入催服务
 * @Author: chenxiang.xuan
 * @Date: 2021/3/18
 * @Version: 1.0
 */
@Service
public class CustomFollowService extends TextService {
    private static final Logger logger = LoggerFactory.getLogger(CustomFollowService.class);

    @Autowired
    private UploadFileService uploadFileService;
    @Autowired
    private NameListEliminateStrategyService nameListEliminateStrategyService;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private PlcCollectionAccountRepository plcCollectionAccountRepository;


    @Value("${file.base.url}")
    private String baseUrl;

    private static final String FOLLOW_IN_TEMPLATE_NAME = "入催模板";
    private static final String FOLLOW_OUT_TEMPLATE_NAME = "出催模板";
    private static final String EXCEL_TYPE = ".xlsx";
    private static final String SPACE_CHAR = "/";

    /**
     * 自定义入催导入
     *
     * @param fileId
     * @param userModel
     */
    public CustomFollowResponse importFollowInTemplate(Long fileId, UserModel userModel) {
        CustomFollowResponse response = new CustomFollowResponse();

        if (Objects.nonNull(fileId)) {
            try (InputStream inputStream = new ByteArrayInputStream(nameListEliminateStrategyService.returnFile(fileId))) {
                ExcelReaderUtils excelUtils = new ExcelReaderUtils();
                List<List<ExcelDataObject>> allExcelDataList = excelUtils.getSheet(inputStream);

                List<CustomFollowDetail> customFollowDetailList = new ArrayList<>();
                List<String> errorMessageList = new ArrayList<>();

                Map<String, Object> personalNoKey = new HashMap<>();
                Map<String, Object> personalNameKey = new HashMap<>();
                Set<String> personalNoSet = new HashSet<>();
                Set<String> accountNumberSet = new HashSet<>();

                for (int i = 0; i < allExcelDataList.size(); i++) {
                    List<ExcelDataObject> excelData = allExcelDataList.get(i);
                    int rowCount = i + 1;
                    int befPersonalNoSetSize = personalNoSet.size();
                    int befAccountNumberSetSize = accountNumberSet.size();

                    if (StringUtils.isBlank(excelData.get(0).getCellData())) {
                        errorMessageList.add("第" + rowCount + "行" + "【请求方式】不能为空");
                        continue;
                    }

                    if (StringUtils.isBlank(excelData.get(1).getCellData())) {
                        errorMessageList.add("第" + rowCount + "行" + "【账户号或者客户号】不能为空");
                        continue;
                    }

                    String reqType = excelData.get(0).getCellData();
                    String cellData = excelData.get(1).getCellData();
                    String personalName = excelData.get(2).getCellData();

                    PlcCollectionAccount collectionAccount = null;

                    if (StringUtils.isBlank(cellData)) {
                        errorMessageList.add("第" + rowCount + "行" + "【客户号】请求方式不对");
                        continue;
                    }

                    CustomFollowDetail customFollowDetail = new CustomFollowDetail();

                    if ("账户号".equals(reqType)) {
                        if (StringUtils.isBlank(cellData)) {
                            errorMessageList.add("第" + rowCount + "行" + "账户号值为空");
                            continue;
                        }

                        collectionAccount = plcCollectionAccountRepository.findByAccountNumberAndIsDelete(cellData, "N");
                        if (null != collectionAccount) {
                            errorMessageList.add("第" + rowCount + "行" + "数据已存在入催表");
                            continue;
                        } else {
                            accountNumberSet.add(cellData);
                            if (befAccountNumberSetSize != accountNumberSet.size()) {
                                // 账户号set长度更新
                                customFollowDetail.setAccountNumber(cellData);
                            } else {
                                errorMessageList.add("第" + rowCount + "行" + "excel内【账户号】数据重复");
                                continue;
                            }
                        }
                        customFollowDetail.setCaseMode(CustomFollowMode.ACCOUNT_NUMBER.getValue());
                    } else if ("客户号".equals(reqType)) {
                        if (StringUtils.isBlank(cellData)) {
                            errorMessageList.add("第" + rowCount + "行" + "客户号值为空");
                            continue;
                        }

                        collectionAccount = plcCollectionAccountRepository.findByPersonalNoAndIsDelete(cellData, "N");
                        if (null != collectionAccount) {
                            errorMessageList.add("第" + rowCount + "行" + "数据已存在入催表");
                            continue;
                        } else {
                            personalNoSet.add(cellData);
                            if (befPersonalNoSetSize != personalNoSet.size()) {
                                customFollowDetail.setPersonalNo(cellData);

                                if (!StringUtils.isBlank(personalName)) {
                                    customFollowDetail.setPersonalName(personalName);
                                }
                                personalNoKey.put(cellData, customFollowDetail);
                            } else {
                                errorMessageList.add("第" + rowCount + "行" + "excel内【客户号】数据重复");
                                continue;
                            }
                        }
                        customFollowDetail.setCaseMode(CustomFollowMode.PERSONAL_NUMBER.getValue());
                    } else {
                        errorMessageList.add("第" + rowCount + "行" + "【账户号或客户号】格式输入有误");
                        continue;
                    }


                    customFollowDetail.setCaseNumber(cellData);

                    if (!StringUtils.isBlank(personalName)) {
                        personalNameKey.put(personalName, customFollowDetail);
                        customFollowDetail.setPersonalName(personalName);
                    }

                    customFollowDetailList.add(customFollowDetail);
                }

                if (!errorMessageList.isEmpty()) {
                    // 导出错误信息文件
                    UploadFile file = super.generateTxtFile(errorMessageList, String.valueOf(System.currentTimeMillis()));
                    response.setIsSuccess(CommonFlag.NO);
                    response.setUrl(file.getUrl());
                } else {
                    response.setIsSuccess(CommonFlag.YES);
                }

                response.setSuccessCount(customFollowDetailList.size());
                response.setErrorCount(allExcelDataList.size() - customFollowDetailList.size());
                response.setCustomFollowDetailList(customFollowDetailList);
                response.setPersonalNameKey(JSON.toJSONString(personalNameKey));
                response.setPersonalNoKey(JSON.toJSONString(personalNoKey));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return response;
    }

    /**
     * 自定义出催导入
     *
     * @param fileId
     * @param userModel
     */
    public CustomFollowResponse importFollowOutTemplate(Long fileId, UserModel userModel) {
        CustomFollowResponse response = new CustomFollowResponse();

        if (Objects.nonNull(fileId)) {
            try (InputStream inputStream = new ByteArrayInputStream(nameListEliminateStrategyService.returnFile(fileId))) {
                ExcelReaderUtils excelUtils = new ExcelReaderUtils();
                List<List<ExcelDataObject>> allExcelDataList = excelUtils.getSheet(inputStream);

                List<CustomFollowDetail> customFollowDetailList = new ArrayList<>();
                List<String> errorMessageList = new ArrayList<>();

                Map<String, Object> personalNoKey = new HashMap<>();
                Map<String, Object> personalNameKey = new HashMap<>();
                Set<String> personalNoSet = new HashSet<>();


                Type type = new TypeToken<CustomFollowDetail>() {
                }.getType();

                for (int i = 0; i < allExcelDataList.size(); i++) {
                    List<ExcelDataObject> excelData = allExcelDataList.get(i);
                    int rowCount = i + 1;
                    int befPersonalNoSetSize = personalNoSet.size();

                    String personalNo = excelData.get(0).getCellData();
                    String cellData = excelData.get(1).getCellData();

                    if (StringUtils.isBlank(excelData.get(0).getCellData())) {
                        errorMessageList.add("第" + rowCount + "行" + "【客户号】不能为空");
                        continue;
                    }
                    // 自定义出催的导入的案件，只能是自定义入催存在的案件才可以
                    PlcCollectionAccount collectionAccount = plcCollectionAccountRepository.findByPersonalNoAndIsDelete(personalNo, "N");

                    if (null == collectionAccount) {
                        errorMessageList.add("第" + rowCount + "行" + "导入的案件不是自定义入催的案件");
                        continue;
                    }
                    personalNoSet.add(personalNo);

                    if (befPersonalNoSetSize != personalNoSet.size()) {
                        CustomFollowDetail customFollowDetail = modelMapper.map(collectionAccount, type);
                        if (StringUtils.isNotBlank(cellData)) {
                            customFollowDetail.setPersonalName(cellData);
                        }
                        customFollowDetailList.add(customFollowDetail);

                        if (StringUtils.isNotBlank(customFollowDetail.getPersonalName())) {
                            String personalName = customFollowDetail.getPersonalName();
                            personalNameKey.put(personalName, customFollowDetail);
                        }

                        personalNoKey.put(personalNo, customFollowDetail);
                    } else {
                        errorMessageList.add("第" + rowCount + "行" + "excel内【客户号】数据重复");
                        continue;
                    }

                }

                if (!errorMessageList.isEmpty()) {
                    // 导出错误信息文件
                    UploadFile file = super.generateTxtFile(errorMessageList, String.valueOf(System.currentTimeMillis()));
                    response.setIsSuccess(CommonFlag.NO);
                    response.setUrl(file.getUrl());
                } else {
                    response.setIsSuccess(CommonFlag.YES);
                }

                response.setSuccessCount(customFollowDetailList.size());
                response.setErrorCount(allExcelDataList.size() - customFollowDetailList.size());
                response.setCustomFollowDetailList(customFollowDetailList);
                response.setPersonalNameKey(JSON.toJSONString(personalNameKey));
                response.setPersonalNoKey(JSON.toJSONString(personalNoKey));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return response;
    }


    public String downLoadFollowInTemplate() throws IOException {
        return exportTemplate(FOLLOW_IN_TEMPLATE_NAME, FollowInTemplate.class);

    }

    public String downLoadFollowOutTemplate() throws IOException {
        return exportTemplate(FOLLOW_OUT_TEMPLATE_NAME, FollowOutTemplate.class);
    }

    private String exportTemplate(String titleName, Class templateClass) throws IOException {
        String filePath = FileUtils.getTempDirectoryPath().concat(titleName.concat(EXCEL_TYPE));
        ExportUtil.export(filePath, titleName, 0, 0, new ArrayList<>(), templateClass);
        FileInputStream fileInputStream = null;
        try {
            fileInputStream = new FileInputStream(filePath);
            File file = new File(filePath);
            MultipartFile multipartFile = new MockMultipartFile(file.getName(), file.getName(), ContentType.APPLICATION_OCTET_STREAM.toString(), fileInputStream);
            UploadFile uploadFile = uploadFileService.fileUpload(multipartFile);
            return baseUrl + SPACE_CHAR + uploadFile.getId();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }finally {
            fileInputStream.close();
        }

        return null;
    }

    public Page<CustomFollowDetail> findAllByPage(Pageable pageable, CustomFollowRequest request, UserModel userModel) {
        // 导入时间倒序展示
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), new Sort(Sort.Direction.DESC, "createdTime"));
        // 查询条件
        BooleanBuilder queryBuilder = request.generateCaseSearchQueryBuilder();
        Page<PlcCollectionAccount> search = plcCollectionAccountRepository.findAll(queryBuilder, pageable);

        Type type = new TypeToken<List<CustomFollowDetail>>() {
        }.getType();
        List<CustomFollowDetail> customFollowResponseList = modelMapper.map(search.getContent(), type);
        return new PageImpl<>(customFollowResponseList, search.getPageable(), search.getTotalElements());
    }

    /**
     * 入催
     *
     * @param request
     * @return
     */
    public CustomFollowResponse followIn(CustomFollowRequest request, UserModel userModel) {
        Type type = new TypeToken<PlcCollectionAccount>() {
        }.getType();

        request.getCustomFollowDetailList().forEach(customFollowDetail -> {
            PlcCollectionAccount plcCollectionAccount = modelMapper.map(customFollowDetail, type);

            plcCollectionAccount.setModifiedTime(new Date());
            plcCollectionAccount.setCreatedTime(new Date());
            plcCollectionAccount.setIsDelete("N");

            plcCollectionAccount.setCaseType(CustomFollowType.IN.name());
            plcCollectionAccount.setCaseState(CustomFollowState.WAIT.name());
            if (StringUtils.isNotBlank(plcCollectionAccount.getAccountNumber())) {
                plcCollectionAccount.setCaseMode(CustomFollowMode.ACCOUNT_NUMBER.name());
            } else if (StringUtils.isNotBlank(plcCollectionAccount.getPersonalNo())) {
                plcCollectionAccount.setCaseMode(CustomFollowMode.PERSONAL_NUMBER.name());
            }
            plcCollectionAccount.setOperatorId(userModel.getUserId());
            plcCollectionAccount.setOperatorName(userModel.getUserName());
            plcCollectionAccountRepository.save(plcCollectionAccount);
        });

        CustomFollowResponse response = new CustomFollowResponse();
        response.setIsSuccess(CommonFlag.YES);
        return response;
    }

    /**
     * 出催
     *
     * @param request
     * @return
     */
    public CustomFollowResponse followOut(CustomFollowRequest request, UserModel userModel) {
        request.getCustomFollowDetailList().forEach(customFollowDetail -> {
            // 出催账户逻辑删除相应数据
            PlcCollectionAccount collectionAccount = plcCollectionAccountRepository.findByPersonalNoAndIsDelete(customFollowDetail.getPersonalNo(), "N");

            collectionAccount.setIsDelete("Y");
            collectionAccount.setCaseType(CustomFollowType.OUT.name());
            plcCollectionAccountRepository.save(collectionAccount);
        });

        CustomFollowResponse response = new CustomFollowResponse();
        response.setIsSuccess(CommonFlag.YES);
        return response;
    }

    public CustomFollowResponse deleteFollowIn(CustomFollowRequest request, UserModel userModel) {
        CustomFollowResponse response = new CustomFollowResponse();

        if (StringUtils.isNotBlank(request.getPersonalNoKey()) && StringUtils.isNotBlank(request.getCaseNumber())) {
            Map<String, Object> personalNoKeyMap = JSON.parseObject(request.getPersonalNoKey(), Map.class);
            personalNoKeyMap.remove(request.getPersonalNo());

            request.setPersonalNoKey(JSON.toJSONString(personalNoKeyMap));
            return refreshFollowIn(request, userModel);
        }

        response.setIsSuccess(CommonFlag.NO);
        return response;
    }

    public CustomFollowResponse refreshFollowIn(CustomFollowRequest request, UserModel userModel) {
        CustomFollowResponse response = new CustomFollowResponse();

        Map<String, JSONObject> personalNoKeyMap = JSON.parseObject(request.getPersonalNoKey(), Map.class);

        List<CustomFollowDetail> customFollowDetailList = new ArrayList<>();
        // 把hashmap还原成list
        personalNoKeyMap.keySet().forEach(personalNo -> {
            JSONObject jsonObject = personalNoKeyMap.get(personalNo);
            CustomFollowDetail customFollowDetail = JSON.parseObject(jsonObject.toJSONString(), CustomFollowDetail.class);
            customFollowDetailList.add(customFollowDetail);
        });

        response.setIsSuccess(CommonFlag.YES);
        response.setCustomFollowDetailList(customFollowDetailList);
        response.setPersonalNoKey(request.getPersonalNoKey());
        return response;
    }

    public CustomFollowResponse searchFollowIn(CustomFollowRequest request, UserModel userModel) {
        CustomFollowResponse response = new CustomFollowResponse();

        if (StringUtils.isNotBlank(request.getPersonalNo())) {
            Map<String, JSONObject> personalNoKeyMap = JSON.parseObject(request.getPersonalNoKey(), Map.class);

            List<CustomFollowDetail> customFollowDetailList = new ArrayList<>();
            // 把hashmap还原成list
            personalNoKeyMap.keySet().forEach(personalNo -> {
                if (personalNo.contains(request.getPersonalNo())) {
                    JSONObject jsonObject = personalNoKeyMap.get(personalNo);
                    CustomFollowDetail customFollowDetail = JSON.parseObject(jsonObject.toJSONString(), CustomFollowDetail.class);
                    customFollowDetailList.add(customFollowDetail);
                }
            });

            response.setIsSuccess(CommonFlag.YES);
            response.setCustomFollowDetailList(customFollowDetailList);
            return response;
        }

        if (StringUtils.isNotBlank(request.getPersonalName())) {
            Map<String, JSONObject> personalNameKeyMap = JSON.parseObject(request.getPersonalNameKey(), Map.class);

            List<CustomFollowDetail> customFollowDetailList = new ArrayList<>();
            // 把hashmap还原成list
            personalNameKeyMap.keySet().forEach(personalName -> {
                if (personalName.contains(request.getPersonalName())) {
                    JSONObject jsonObject = personalNameKeyMap.get(personalName);
                    CustomFollowDetail customFollowDetail = JSON.parseObject(jsonObject.toJSONString(), CustomFollowDetail.class);
                    customFollowDetailList.add(customFollowDetail);
                }
            });

            response.setIsSuccess(CommonFlag.YES);
            response.setCustomFollowDetailList(customFollowDetailList);
            return response;
        }
        return response;
    }

    public CustomFollowResponse deleteById(IdRequest request, UserModel userModel) {
        plcCollectionAccountRepository.deleteById(request.getId());
        CustomFollowResponse response = new CustomFollowResponse();
        response.setIsSuccess(CommonFlag.YES);
        return response;
    }
}
