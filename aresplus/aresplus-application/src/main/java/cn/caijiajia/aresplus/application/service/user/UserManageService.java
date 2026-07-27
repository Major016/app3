package cn.caijiajia.aresplus.application.service.user;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.converter.user.UserConverter;
import cn.caijiajia.aresplus.application.repository.constantconfig.ConstantConfigRepository;
import cn.caijiajia.aresplus.application.repository.user.UserFieldRepository;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.utils.Base64Util;
import cn.caijiajia.aresplus.application.utils.IdGenerator;
import cn.caijiajia.aresplus.application.utils.ImageUtil;
import cn.caijiajia.aresplus.domain.bo.file.Base64File;
import cn.caijiajia.aresplus.domain.bo.file.FileInfo;
import cn.caijiajia.aresplus.domain.bo.user.UserManageListBo;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.FileCategoryEnum;
import cn.caijiajia.aresplus.dto.enums.RedisLockKey;
import cn.caijiajia.aresplus.dto.req.user.manage.UserIdPhotoUploadReq;
import cn.caijiajia.aresplus.dto.req.user.manage.UserManageInfoReq;
import cn.caijiajia.aresplus.dto.req.user.manage.UserManageListReq;
import cn.caijiajia.aresplus.dto.resp.userManage.*;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectionbase.enums.AccountStatus;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionbase.enums.ViolationItemUserScene;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * UserManageService
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class UserManageService {
    @Resource
    private OssService ossService;
    @Resource
    private ConstantConfigRepository constantConfigRepository;
    @Resource
    private UserFieldRepository userFieldRepository;
    @Resource
    private UserRepository userRepository;
    @Resource
    private PlcCollectionFileInfoMapper plcCollectionFileInfoMapper;
    @Resource
    private PlcInnerssoUserMapper plcInnerssoUserMapper;
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private PlcDepartmentMapper plcDepartmentMapper;
    @Resource
    private PlcUserFieldConfigMapper plcUserFieldConfigMapper;
    @Resource
    private PlcExamTaskMapper plcExamTaskMapper;
    @Resource
    private PlcUserViolationItemMapper plcUserViolationItemMapper;
    @Resource
    private UserConverter userConverter;
    @Value("${aresplus.oss.buketName}")
    private String bucketName;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private Configs configs;

    /**
     * 获取用户管理列表
     *
     * @param req req
     * @return PageResponse<UserManageListResp>
     */
    public PageResponse<UserManageListResp> getUserManageList(UserManageListReq req) {
        UserManageListBo userManageListBo = userConverter.toUserManageListBo(req);
        // 分页查询
        PageResponse<UserManageListResp> pageResponse;
        List<PlcUser> plcUserList;
        try (Page<PlcUser> page = PageHelper.startPage(req.getPage(), req.getSize())) {
            // 查询
            plcUserList = plcUserMapper.getMedUserList(userManageListBo);
            if (CollectionUtils.isEmpty(plcUserList)) {
                return PageResponse.empty();
            }
            // 分页
            pageResponse = PageResponse.of(page.getTotal(), page.getPages());
        }
        // 准备数据
        Set<Long> deptIdSet = new HashSet<>();
        List<Long> userIdList = new ArrayList<>();
        plcUserList.forEach(plcUser -> {
            deptIdSet.add(plcUser.getDeptId());
            userIdList.add(plcUser.getId());
        });
        // 部门名称
        List<Department> plcDepartmentList = Optional.ofNullable(plcDepartmentMapper.selectDeptNameByIds(deptIdSet)).orElse(Collections.emptyList());
        Map<Long, String> deptIdAndNameMap = plcDepartmentList.stream()
                .collect(Collectors.toMap(Department::getId, Department::getDeptName));
        // 常量
        List<ConstantConfig> constantConfigList = Optional.ofNullable(constantConfigRepository.queryConstantByParamCache(Constants.MODULE_FILED_CODE, null)).orElse(Collections.emptyList());
        Map<String, String> codeAndValueMap = constantConfigList.stream()
                .collect(Collectors.toMap(ConstantConfig::getParamCode, ConstantConfig::getParamName));
        // 用户模块
        List<PlcUserField> plcUserFieldList = Optional.ofNullable(userFieldRepository.findByUserIdAndFieldCode(userIdList, Collections.singletonList(Constants.MODULE_FILED_CODE))).orElse(Collections.emptyList());
        Map<Long, String> userIdAndfieldValueMap = plcUserFieldList.stream()
                .collect(Collectors.toMap(PlcUserField::getUserId, PlcUserField::getFieldValue));
        // 遍历
        List<UserManageListResp> userManageListRespList = plcUserList.stream().map(plcUser -> {
                    UserManageListResp userManageListResp = userConverter.toUserManageListResp(plcUser);
                    // 机构名称
                    userManageListResp.setDeptName(deptIdAndNameMap.get(plcUser.getDeptId()));
                    // 模块
                    String module = userIdAndfieldValueMap.get(plcUser.getId());
                    if (StringUtils.isNotBlank(module)) {
                        userManageListResp.setModuleDesc(codeAndValueMap.get(module));
                    }
                    return userManageListResp;
                }
        ).collect(Collectors.toList());
        // 返回
        pageResponse.setContent(userManageListRespList);
        return pageResponse;
    }

    /**
     * 获取调解用户列表
     *
     * @param req UserManageListReq
     * @return PageResponse<UserManageListResp>
     */
    public PageResponse<MedUserManageListResp> getMediationUserList(UserManageListReq req) {
        // req
        UserManageListBo userManageListBo = userConverter.toUserManageListBo(req);
        // 分页查询
        PageResponse<MedUserManageListResp> pageResponse;
        List<PlcUser> plcUserList;
        try (Page<PlcUser> page = PageHelper.startPage(req.getPage(), req.getSize())) {
            // 查询
            plcUserList = plcUserMapper.getMedUserList(userManageListBo);
            if (CollectionUtils.isEmpty(plcUserList)) {
                return PageResponse.empty();
            }
            // 分页
            pageResponse = PageResponse.of(page.getTotal(), page.getPages());
        }
        // 准备数据
        List<Long> userIdList = new ArrayList<>();
        plcUserList.forEach(plcUser -> {
            userIdList.add(plcUser.getId());
        });
        // 常量
        List<ConstantConfig> constantConfigList = Optional.ofNullable(constantConfigRepository.queryConstantByParamCache(Constants.MODULE_FILED_CODE, null)).orElse(Collections.emptyList());
        Map<String, String> codeAndValueMap = constantConfigList.stream()
                .collect(Collectors.toMap(ConstantConfig::getParamCode, ConstantConfig::getParamName));
        // 用户模块
        List<PlcUserField> plcUserFieldList = Optional.ofNullable(userFieldRepository.findByUserIdAndFieldCode(userIdList, Collections.singletonList(Constants.MODULE_FILED_CODE))).orElse(Collections.emptyList());
        Map<Long, String> userIdAndfieldValueMap = plcUserFieldList.stream()
                .collect(Collectors.toMap(PlcUserField::getUserId, PlcUserField::getFieldValue));
        // 遍历
        List<MedUserManageListResp> userManageListRespList = plcUserList.stream().map(plcUser -> {
                    MedUserManageListResp userManageListResp = userConverter.toMedUserManageListResp(plcUser);
                    // 模块
                    String module = userIdAndfieldValueMap.get(plcUser.getId());
                    if (StringUtils.isNotBlank(module)) {
                        userManageListResp.setModuleDesc(codeAndValueMap.get(module));
                    }
                    return userManageListResp;
                }
        ).collect(Collectors.toList());
        // 返回
        pageResponse.setContent(userManageListRespList);
        return pageResponse;
    }

    /**
     * 获取用户管理详情
     *
     * @param req req
     * @return UserManageInfoResp
     */
    public UserManageInfoResp getUserManageInfo(UserManageInfoReq req) {
        Long id = req.getId();
        // 查询用户
        PlcUser plcUser = plcUserMapper.findByPrimaryKey(id);
        if (plcUser == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "用户不存在");
        }
        // 转换数据
        UserManageInfoResp userManageInfoResp = userConverter.toUserManageInfoResp(plcUser);
        // 用户属性
        userManageInfoResp.setUserFields(this.getUserFieldResp(id));
        // 北森信息
        PlcInnerssoUser plcInnerssoUser = plcInnerssoUserMapper.selectByUserIdAndIsDeleted(plcUser.getUserName(), CommonFlag.NO.getCodeIntValue().byteValue());
        userManageInfoResp.setInnerssoUser(userConverter.toPlcInnerssoUser(plcInnerssoUser));
        // 机构名称
        String deptName = plcDepartmentMapper.selectDeptNameById(plcUser.getDeptId());
        userManageInfoResp.setDeptName(deptName);
        // 人员类型
        Map<String, String> personnelTypeCodeAndValueMap = constantConfigRepository.queryConstantByParamCacheMap(Constants.PERSONNEL_TYPE_CODE);
        userManageInfoResp.setUserTypeDesc(personnelTypeCodeAndValueMap.get(plcUser.getUserType()));
        // 擅长领域
        userManageInfoResp.setExpertiseAreasDesc(constantConfigRepository.transformExpertiseAreasDesc(Constants.EXPERTISE_AREAS_CODE, plcUser.getExpertiseAreas()));
        // 作业标签
        Map<String, String> jlbCodeAndValueMap = constantConfigRepository.queryConstantByParamCacheMap(Constants.JLB_CODE);
        userManageInfoResp.setJobLabelDesc(jlbCodeAndValueMap.get(plcUser.getJobLabel()));
        // 分案情况
        Map<String, String> caseDiscountCodeAndValueMap = constantConfigRepository.queryConstantByParamCacheMap(Constants.CASE_DISCOUNT_CODE);
        userManageInfoResp.setCaseDiscountDesc(caseDiscountCodeAndValueMap.get(plcUser.getCaseDiscount()));
        return userManageInfoResp;
    }

    /**
     * 获取用户属性
     *
     * @param id 用户Id
     * @return List<UserFieldResp>
     */
    private List<UserFieldResp> getUserFieldResp(Long id) {
        // 获取用户属性配置
        List<PlcUserField> plcUserFieldList = Optional.ofNullable(userFieldRepository.selectSimpleByUserId(id)).orElse(Collections.emptyList());
        // 获取用户模块
        Map<String, PlcUserField> fieldCodeAndPlcUserFieldMap = plcUserFieldList.stream()
                .filter(plcUserField -> StringUtils.isNotBlank(plcUserField.getFieldCode()) && StringUtils.isNotBlank(plcUserField.getFieldValue()))
                .collect(Collectors.toMap(PlcUserField::getFieldCode, plcUserField -> plcUserField, (k1, k2) -> k2));
        // 从db中获取fieldCode
        List<PlcUserFieldConfig> plcUserFieldConfigList = Optional.ofNullable(plcUserFieldConfigMapper.selectSimpleByAll()).orElse(Collections.emptyList());
        return plcUserFieldConfigList.stream()
                .map(plcUserFieldConfig -> {
                    // 处理属性基本数据
                    UserFieldResp userFieldResp = userConverter.toUserFieldResp(plcUserFieldConfig);
                    // 处理属性值
                    String fieldCode = plcUserFieldConfig.getFieldCode();
                    PlcUserField plcUserField = fieldCodeAndPlcUserFieldMap.get(fieldCode);
                    if (plcUserField == null) {
                        return userFieldResp;
                    }
                    // 属性值
                    String fieldValue = plcUserField.getFieldValue();
                    userFieldResp.setFieldValue(fieldValue);
                    // 翻译常量内容
                    String fieldValueDesc = this.getFieldValueDesc(fieldValue, plcUserFieldConfig, fieldCodeAndPlcUserFieldMap);
                    // 尝试翻译
                    userFieldResp.setFieldValueDesc(fieldValueDesc);
                    return userFieldResp;
                    // sort
                }).sorted(Comparator.comparing(UserFieldResp::getPage, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(UserFieldResp::getSort, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    /**
     * 翻译属性值
     *
     * @param fieldValue                  属性值
     * @param plcUserFieldConfig          属性配置
     * @param fieldCodeAndPlcUserFieldMap 属性值map
     * @return String
     */
    private String getFieldValueDesc(String fieldValue, PlcUserFieldConfig plcUserFieldConfig,
                                     Map<String, PlcUserField> fieldCodeAndPlcUserFieldMap) {
        // 属性值
        String constantCode = plcUserFieldConfig.getConstantCode();
        // 如果用户属性配置存在父级，则使用父级的值，查询常量配置。目的为了联动父子集常量
        String parentCode = plcUserFieldConfig.getParentCode();
        if (StringUtils.isNotBlank(parentCode)) {
            PlcUserField parentPlcUserField = fieldCodeAndPlcUserFieldMap.get(parentCode);
            constantCode = parentPlcUserField.getFieldValue();
        }
        if (StringUtils.isBlank(constantCode)) {
            // 兜底
            return fieldValue;
        }
        // 翻译常量内容
        Map<String, String> constantCodeAndValueMap = constantConfigRepository.queryConstantByParamCacheMap(constantCode);
        // 尝试翻译
        return constantCodeAndValueMap.getOrDefault(fieldValue, fieldValue);
    }

    /**
     * 用户证件照保存【新增or更新】
     *
     * @param req req
     */
    public void uploadUserIdPhoto(UserIdPhotoUploadReq req) {
        // req
        Long userId = req.getId();
        FileInfo idPhotoFile = req.getIdPhotoFile();
        String fileName = idPhotoFile.getFileName();
        String fileBase64 = idPhotoFile.getFileBase64();
        if (StringUtils.isBlank(fileName) || StringUtils.isBlank(fileBase64)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "文件名称、文件内容必传");
        }
        // 查询用户
        int count = plcUserMapper.countById(userId);
        if (count == 0) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "用户不存在");
        }
        // 原图
        // 分割Base64头
        Base64File base64File = Base64Util.parseBase64(fileBase64);
        String contentType = base64File.getContentType();
        String fileBase64Content = base64File.getFileBase64();
        byte[] sourceImageFile = Base64.getDecoder().decode(fileBase64Content);
        byte[] compressImageFile;
        // 压缩
        try {
            compressImageFile = ImageUtil.compressImageToByteArray(sourceImageFile, configs.getUserIdPhotoImageCompressConfig());
        } catch (IOException e) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "文件压缩异常，请重新上传！");
        }
        // 上传原图
        String sourceImageFilePath = this.uploadUserIdPhotoFile2Oss(fileName, sourceImageFile, contentType);
        // 上传压缩图
        String compressImageFilePath = this.uploadUserIdPhotoFile2Oss(fileName, compressImageFile, contentType);
        // 组装文件关联记录
        PlcCollectionFileInfo sourceImageFileInfo = this.assemblePlcCollectionFileInfo(userId, fileName, FileCategoryEnum.USER_ID_PHOTO.getCode(), sourceImageFilePath);
        PlcCollectionFileInfo compressImageFileInfo = this.assemblePlcCollectionFileInfo(userId, fileName, FileCategoryEnum.THUMBNAIL_USER_ID_PHOTO.getCode(), compressImageFilePath);
        // 加锁
        String key = RedisLockKey.USER_ID_PHOTO_SAVE.getCode() + userId;
        boolean isLock = distributedLock.tryLock(key);
        if (isLock) {
            try {
                // 保存
                userRepository.saveUserIdPhotoLink(userId, sourceImageFileInfo, compressImageFileInfo);
            } finally {
                distributedLock.unlock(key);
            }
        }
    }

    /**
     * 组装文件关联
     *
     * @param userId   用户
     * @param fileName 文件名称
     * @param category 分类
     * @param filePath 文件路径
     * @return PlcCollectionFileInfo
     */
    private PlcCollectionFileInfo assemblePlcCollectionFileInfo(Long userId, String fileName, String category, String filePath) {
        PlcCollectionFileInfo plcCollectionFileInfo = new PlcCollectionFileInfo();
        // unionId
        plcCollectionFileInfo.setUnionId(userId);
        // 文件名称
        plcCollectionFileInfo.setFileName(fileName);
        // 桶名称
        plcCollectionFileInfo.setBucketName(bucketName);
        // 分类
        plcCollectionFileInfo.setCategory(category);
        // 文件路径
        plcCollectionFileInfo.setFilePath(filePath);
        return plcCollectionFileInfo;
    }

    /**
     * 用户证件照上传到Oss
     *
     * @param fileName    文件名称
     * @param file        文件内容
     * @param contentType 文件头
     * @return String
     */
    private String uploadUserIdPhotoFile2Oss(String fileName, byte[] file, String contentType) {
        // 新文件名称
        String newFileName = IdGenerator.randomUUID();
        // 新文件路径
        String fileOssPath = Constants.USER_ID_PHOTO_FOLDER_NAME;
        boolean uploadResult;
        try {
            // 上传文件
            uploadResult = ossService.uploadFile(bucketName, fileOssPath, newFileName, new ByteArrayInputStream(file), StringUtils.isBlank(contentType) ? "image/jpeg" : contentType);
        } catch (Exception e) {
            log.info("approval file upload fail,fileName:{}", fileName);
            throw new CjjClientException(ErrorResponseConstant.UPLOAD_FILE_ERROR_CODE, ErrorResponseConstant.UPLOAD_FILE_ERROR_MSG);
        }
        // 是否上传成功
        if (!uploadResult) {
            throw new CjjClientException(ErrorResponseConstant.UPLOAD_FILE_ERROR_CODE, ErrorResponseConstant.UPLOAD_FILE_ERROR_MSG);
        }
        return fileOssPath + Constants.SEPARATOR + newFileName;
    }

    /**
     * 获取调解员证件照
     *
     * @param id       id
     * @param category 分类
     * @return FileInfo
     */
    public FileInfo getUserIdPhoto(Long id, String category) {
        // 查询用户
        int count = plcUserMapper.countById(id);
        if (count == 0) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "用户不存在");
        }
        // 获取文件记录
        PlcCollectionFileInfo plcCollectionFileInfo = plcCollectionFileInfoMapper.findOneByUnionIdAndCategory(id, category);
        if (plcCollectionFileInfo == null) {
            log.debug("no file record,unionId:{}", id);
            return null;
        }
        String bucketName = plcCollectionFileInfo.getBucketName();
        String filePath = plcCollectionFileInfo.getFilePath();
        // 下载文件
        try (InputStream inputStream = ossService.downloadFile(bucketName, filePath)) {
            // 读取文件
            byte[] bytes = IOUtils.toByteArray(inputStream);
            // 组装返回
            FileInfo fileInfo = new FileInfo();
            fileInfo.setFileName(plcCollectionFileInfo.getFileName());
            fileInfo.setFileBase64(Base64.getEncoder().encodeToString(bytes));
            return fileInfo;
        } catch (IOException e) {
            log.error("download file Error,unionId:{},fileId:{}", id, plcCollectionFileInfo.getId(), e);
            return null;
        }
    }

    /**
     * 解锁用户
     *
     * @param id         userId
     * @param cancelExam 是否取消考试
     * @return UnlockUserResp
     */
    @Transactional(rollbackFor = Exception.class)
    public UnlockUserResp unlockUser(Long id, String cancelExam) {
        // 查询用户
        PlcUser plcUser = plcUserMapper.findByPrimaryKey(id);
        if (plcUser == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "用户不存在");
        }
        // 解锁用户
        plcUserMapper.unlockUserById(id, AccountStatus.NORMAL.getCode());
        // 取消考试(如需要)
        if (StringUtils.isNotBlank(cancelExam) && "Y".equals(cancelExam)) {
            // 更新考试状态
            plcExamTaskMapper.updateDelFlgByUserId(id);
            // 删除违规考试-违规项
            plcUserViolationItemMapper.deleteByUserIdAndUseScene(id, ViolationItemUserScene.VIOLATION.name());
        }
        return new UnlockUserResp();
    }
}
