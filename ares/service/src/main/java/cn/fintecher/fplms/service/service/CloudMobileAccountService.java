package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.enums.DeleteStatus;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.collectionbase.resp.DepartmentVo;
import cn.caijiajia.collectioncore.common.req.MsgInfoReq;
import cn.caijiajia.collectioncore.common.resp.PcPhoneMsgResp;
import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.req.RunBizFlowReq;
import cn.caijiajia.collectionengine.resp.RunBizFlowResp;
import cn.caijiajia.contactinfrastructure.common.req.WorkPhoneCloudMsgSendReq;
import cn.caijiajia.contactinfrastructure.common.resp.ResultDto;
import cn.caijiajia.contactinfrastructure.common.resp.WorkPhoneDeviceInfo;
import cn.caijiajia.contactinfrastructure.feignclient.CloudWorkPhoneFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.request.WorkPhoneFeignClientRequest;
import cn.fintecher.fplms.common.utils.ShortUUID;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.MobileAccount;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.feign.CollectionCoreFeignClient;
import cn.fintecher.fplms.service.feign.WorkPhoneFeignClient;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.ApplyResponse;
import cn.fintecher.fplms.service.model.response.CommonResult;
import cn.fintecher.fplms.service.model.response.TmpltReceiveListResponse;
import cn.fintecher.fplms.service.model.response.TmpltSendListResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.ExcelUtils;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static cn.fintecher.fplms.entity.managentment.QUser.user;

/**
 * CloudMobileAccountService
 * @Author: wangtianqi
 * @Date: 2024/11/19 15:28
 * @Project: ares
 */
@Slf4j
@Service
public class CloudMobileAccountService {

    private static final String DISTRIBUTE_LOCK_CONSTANT="ares:cloud_mobile_account:lock:";

    private static final String IMPORT_TYPE_ADD="add";

    private static final String IMPORT_TYPE_REMOVE="remove";

    private static final String XLS = "xls";

    private static final String XLSX = "xlsx";

    public static final String REGEX_MOBILE = "1\\d{10}";

    private static final int IMPORT_MAX_SIZE = 500;


    @Resource
    private DistributedLock distributedLock;

    @Autowired
    private PlcCloudMobileAccountRepository plcCloudMobileAccountRepository;

    @Autowired
    private PlcCloudMobileAccountLogRepository plcCloudMobileAccountLogRepository;

    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;

    @Resource
    private UserRepository userRepository;

    @Autowired
    private CloudWorkPhoneFeignClient cloudWorkPhoneFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private CollectionengineFeignClient collectionengineFeignClient;

    @Autowired
    private CaseApplyRecordService caseApplyRecordService;

    @Autowired
    private PlcMobileOperationLogRepository plcMobileOperationLogRepository;

    @Autowired
    private PlcWorkPhoneSuspendRecordRepository plcWorkPhoneSuspendRecordRepository;

    @Autowired
    private SystemParamRepository systemParamRepository;

    @Autowired
    private WorkPhoneFeignClient workPhoneFeignClient;

    @Autowired
    private CollectionCoreFeignClient collectionCoreFeignClient;

    @Autowired
    private PlcCallRecordServer plcCallRecordServer;


    /**
     * 根据员工用户名查询云手机账号
     * @param staffUserName 员工用户名
     * @return 云手机账号
     */
    public String queryMobileAccountByUserName(String staffUserName) {
        PlcCloudMobileAccount userAccount = plcCloudMobileAccountRepository.selectByStaffUserName(staffUserName, DeleteStatus.NO.getCode());
        if (userAccount == null) {
            return StringUtils.EMPTY;
        }
        return userAccount.getMobileAccount();
    }



    /**
     * 根据员工用户名查询云手机账号对应的手机号
     * @param staffUserName 员工用户名
     * @return 云手机账号对应的手机号
     */
    public String queryDeviceByUserName(String staffUserName) {
        PlcCloudMobileAccount userAccount = plcCloudMobileAccountRepository.selectByStaffUserName(staffUserName, DeleteStatus.NO.getCode());
        if (userAccount == null) {
            return StringUtils.EMPTY;
        }
        //获取云手机的手机号
        ResultDto<WorkPhoneDeviceInfo> workPhoneDeviceInfoResultDto = cloudWorkPhoneFeignClient.getDeviceInfo(userAccount.getMobileAccount());
        if(Objects.nonNull(workPhoneDeviceInfoResultDto.getData()) && StringUtils.isNoneBlank(workPhoneDeviceInfoResultDto.getData().getPhone())) {
            // 获取设备手机号
            return workPhoneDeviceInfoResultDto.getData().getPhone();
        }
        return StringUtils.EMPTY;
    }



    /**
     * 添加云手机账号
     *
     * 该方法用于将一个云手机账号与员工用户名关联起来，以便在云手机管理平台上进行管理和操作
     *
     * @param staffUserName 员工用户名，用于标识云手机账号所属的员工
     * @param mobileAccount 云手机账号，员工在云手机管理平台上使用的账号
     * @param operatorName 操作者姓名，记录最后一次对此账号进行操作的管理员或员工姓名
     */
    public void addCloudMobileAccount(String staffUserName, String mobileAccount, String operatorName) {
        String lockKey = DISTRIBUTE_LOCK_CONSTANT + staffUserName;
        distributedLock.lock(lockKey);
        try {
            // check 用户账号是否已分配过
            PlcCloudMobileAccount userAccount = plcCloudMobileAccountRepository.selectByStaffUserName(staffUserName, DeleteStatus.NO.getCode());
            if(userAccount != null) {
                log.warn("CloudMobileAccountService.addCloudMobileAccount fail cause by user already have, request:{}, {} ", staffUserName, mobileAccount);
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"该用户已分配过云手机账号！");
            }
            // check 是否云手机账号已分配
            PlcCloudMobileAccount checkAccount = plcCloudMobileAccountRepository.selectByCloudMobileAccount(mobileAccount, DeleteStatus.NO.getCode());
            if(checkAccount != null) {
                log.warn("CloudMobileAccountService.addCloudMobileAccount fail cause by already added, request:{}, {} mobileUser:{}", staffUserName, mobileAccount, checkAccount.getStaffUserName());
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"该云手机账号已分配给" + checkAccount.getStaffUserName() + "，请重新输入！");
            }
            PlcCloudMobileAccount account = PlcCloudMobileAccount.builder()
                .staffUserName(staffUserName)
                .mobileAccount(mobileAccount)
                .isDeleted(DeleteStatus.NO.getCode())
                .createdBy(operatorName)
                .updatedBy(operatorName)
                .createdAt(new Date())
                .updatedAt(new Date())
                .build();
            plcCloudMobileAccountRepository.save(account);
            // 记录日志
            plcCloudMobileAccountLogRepository.save(convertAccountLog(account));
        } finally {
            distributedLock.unlock(lockKey);
        }
    }


    /**
     * 移除云手机账户
     *
     * 该方法用于从系统中移除指定的云手机账户它通常在员工离开公司或更换岗位时被调用，
     * 以确保公司资源的安全和账户信息的准确性
     *
     * @param staffUserName 员工用户名，用于标识要移除账户的员工
     * @param operator 操作者，记录谁执行了移除操作，用于审计和追踪
     */
    public void removeCloudMobileAccount(String staffUserName, String operator) {
        // 内部流程数据捕获下异常
        try {
            remove(staffUserName, operator);
        } catch (Exception e) {
            log.error("removeCloudMobileAccount error,staffUserName:{}, operator:{}", staffUserName, operator, e);
        }

    }


    /**
     * 删除指定员工的云手机账户
     * 如果账户存在，则进行硬删除，并记录操作日志
     *
     * @param staffUserName 员工用户名，用于识别特定的云手机账户
     * @param operator 操作者，用于记录是谁执行了删除操作
     */
    public void remove(String staffUserName, String operator){
        // check 账户是否有云手机，有就硬删除
        PlcCloudMobileAccount checkAccount = plcCloudMobileAccountRepository.selectByStaffUserName(staffUserName, DeleteStatus.NO.getCode());
        if(checkAccount == null) {
            return;
        }
        String lockKey = DISTRIBUTE_LOCK_CONSTANT + staffUserName;
        distributedLock.lock(lockKey);
        try {
            plcCloudMobileAccountRepository.deleteByStaffUserName(staffUserName);
            PlcCloudMobileAccountLog accountLog = convertAccountLog(checkAccount);
            accountLog.setIsDeleted(DeleteStatus.YES.getCode());
            accountLog.setCreatedBy(operator);
            accountLog.setCreatedAt(new Date());
            accountLog.setUpdatedAt(new Date());
            // 记录日志
            plcCloudMobileAccountLogRepository.save(accountLog);
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 获取云手机账号列表
     *
     * @param request 云手机账号列表请求对象，包含筛选条件等信息
     * @param pageable 分页信息，包括当前页码和每页大小
     * @return 返回一个分页对象，包含云手机账号信息的Map列表
     */
    public Page<PlcCloudMobileAccountQueryInfo> listCloudMobileAccount(CloudMobileAccountListRequest request, Pageable pageable) {
        log.info("listCloudMobileAccount req:{} page:{}", JSON.toJSONString(request), JSON.toJSONString(pageable));
        //plc_user 为主表关联查询出来
        List<String> userNames = null;
        List<String> mobileAccounts = null;
        if(StringUtils.isNotEmpty(request.getUserName())) {
            userNames = new ArrayList<>();
            userNames.add(request.getUserName());
        }
        if(CollectionUtils.isNotEmpty(request.getUserNames())) {
            userNames = new ArrayList<>(request.getUserNames());
        }
        if(StringUtils.isNotEmpty(request.getMobileAccount())) {
            mobileAccounts = new ArrayList<>();
            mobileAccounts.add(request.getMobileAccount());
        }
        if(CollectionUtils.isNotEmpty(request.getMobileAccounts())) {
            mobileAccounts = new ArrayList<>(request.getMobileAccounts());
        }
        List<PlcCloudMobileAccountQueryInfo> results = new ArrayList<>();
        Page<Map<String, Object>> pageInfos = plcCloudMobileAccountRepository.findUserWithCloudMobileAccount(request.getRealName(), userNames, mobileAccounts, pageable);
        if(CollectionUtils.isNotEmpty(pageInfos.getContent())) {
            List<DepartmentVo> list = systemBasisFeignClient.queryAllDepartmentVos();
            Map<Long, String> map = list.stream().collect(Collectors.toMap(DepartmentVo::getId, DepartmentVo::getDeptName));
            pageInfos.getContent().forEach(item -> {
                PlcCloudMobileAccountQueryInfo plcCloudMobileAccountQueryInfo = JSON.parseObject(JSON.toJSONString(item), PlcCloudMobileAccountQueryInfo.class);
                plcCloudMobileAccountQueryInfo.setDeptName(map.get(plcCloudMobileAccountQueryInfo.getDeptId()));
                if(Objects.nonNull(plcCloudMobileAccountQueryInfo.getCreatedAtDate())) {
                    plcCloudMobileAccountQueryInfo.setCreatedAt(DateUtils.convert2Str(plcCloudMobileAccountQueryInfo.getCreatedAtDate(), DateUtils.YMDHMS2));
                }
                results.add(plcCloudMobileAccountQueryInfo);
            });
        }
        return new PageImpl<>(results, pageInfos.getPageable(), pageInfos.getTotalElements());
    }

    private PlcCloudMobileAccountLog convertAccountLog(PlcCloudMobileAccount account) {
        return PlcCloudMobileAccountLog.builder()
                .staffUserName(account.getStaffUserName())
                .mobileAccount(account.getMobileAccount())
                .isDeleted(DeleteStatus.NO.getCode())
                .createdBy(account.getCreatedBy())
                .createdAt(new Date())
                .updatedAt(new Date())
                .build();
    }


    /**
     * 导入云手机账号
     *
     * @param multipartFile 文件对象，包含要导入的云手机账号信息
     * @param userModel 当前登录的用户信息
     * @return 返回一个ResponseEntity对象，包含导入结果信息
     * @throws IOException 如果读取文件时发生异常，将抛出IOException异常
     */
   public ResponseEntity importAddCloudMobileAccount(MultipartFile multipartFile, UserModel userModel) throws IOException {
       Workbook workbook = null;
       String fileName = multipartFile.getOriginalFilename();
       List<String> errorList = new ArrayList<>();
       try {
           if (fileName.endsWith(XLSX)) {
               workbook = new XSSFWorkbook(multipartFile.getInputStream());
           } else {
               throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "请上传xlsx格式文件！");
           }
       } catch (Exception e) {
           log.error("importAddCloudMobileAccount，云手机账号校验失败", e);
           if (e instanceof CjjClientException) {
               throw e;
           }
           throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "云手机账号校验失败！");
       }
       Sheet sheet = workbook.getSheet("Sheet1");
       int rowNum = sheet.getLastRowNum();
       Integer maxNum = IMPORT_MAX_SIZE + 1;
       if (rowNum > maxNum) {
           errorList.add("文件内记录不能超过"+IMPORT_MAX_SIZE+"条");
           Map<String, Object> map = Maps.newHashMap();
           if(CollectionUtils.isNotEmpty(errorList)) {
               map.put("status", "checkError");
               map.put("message", errorList);
               return ResponseEntity.ok(map);
           }
       }
       if(rowNum < 2){
           errorList.add("文件内空记录");
           Map<String, Object> map = Maps.newHashMap();
           if(CollectionUtils.isNotEmpty(errorList)) {
               map.put("status", "checkError");
               map.put("message", errorList);
               return ResponseEntity.ok(map);
           }
       }
       List<String> userNames = Lists.newArrayList();
       List<String> cloudMobileAccounts = Lists.newArrayList();
       Set<String> repeatUserNames = Sets.newHashSet();
       Set<String> repeatCloudMobileAccounts = Sets.newHashSet();
       // check repeat
       for (int i = 2; i < rowNum + 1; i++) {
           if (Objects.nonNull(sheet.getRow(i))) {
               if(Objects.nonNull(sheet.getRow(i).getCell(0))) {
                   String userName = ExcelUtils.getCellStringVal(sheet.getRow(i).getCell(0));
                   if(StringUtils.isNotEmpty(userName)){
                       if(userNames.contains(userName)) {
                           repeatUserNames.add(userName);
                       } else {
                           userNames.add(userName);
                       }
                   }
               }
               if(Objects.nonNull(sheet.getRow(i).getCell(1))) {
                   String cloudMobileAccount = ExcelUtils.getCellStringVal(sheet.getRow(i).getCell(1));
                   if(StringUtils.isNotEmpty(cloudMobileAccount)){
                       if(cloudMobileAccounts.contains(cloudMobileAccount)) {
                           repeatCloudMobileAccounts.add(cloudMobileAccount);
                       } else {
                           cloudMobileAccounts.add(cloudMobileAccount);
                       }
                   }
               }
           }
       }
       if(CollectionUtils.isNotEmpty(repeatUserNames)) {
           errorList.add("用户名重复: " + String.join("、", repeatUserNames));
       }
       if(CollectionUtils.isNotEmpty(repeatCloudMobileAccounts)) {
           errorList.add("云手机账号重复: " + String.join("、", repeatCloudMobileAccounts));
       }
       // check 用户账号是否已分配过
       List<PlcCloudMobileAccount> checkUserNameAccounts = plcCloudMobileAccountRepository.selectByStaffUserNames(userNames, DeleteStatus.NO.getCode());
       List<String> checkedUserNames = Lists.newArrayList();
       if(CollectionUtils.isNotEmpty(checkUserNameAccounts)) {
           checkedUserNames.addAll(checkUserNameAccounts.stream().map(PlcCloudMobileAccount::getStaffUserName).collect(Collectors.toList()));
       }
       // check 是否云手机账号已分配
       List<PlcCloudMobileAccount> checkMobileAccounts = plcCloudMobileAccountRepository.selectByCloudMobileAccounts(cloudMobileAccounts, DeleteStatus.NO.getCode());
       List<String> checkedMobileAccounts = Lists.newArrayList();
       if(CollectionUtils.isNotEmpty(checkMobileAccounts)) {
           checkedMobileAccounts.addAll(checkMobileAccounts.stream().map(PlcCloudMobileAccount::getMobileAccount).collect(Collectors.toList()));
       }
       Map<String, String> needAddMap = Maps.newHashMap();
       // 开始解析
       for (int i = 2; i < rowNum + 1; i++) {
           Row row = sheet.getRow(i);
           if (Objects.nonNull(row)) {
               if((Objects.isNull(row.getCell(0)) || StringUtils.isEmpty(row.getCell(0).getStringCellValue()))
                       && (Objects.isNull(row.getCell(1)) || StringUtils.isEmpty(row.getCell(1).getStringCellValue()))) {
                   //该行为空
                   errorList.add(String.format("第%s行:「用户名」未填写, 「云手机账号」未填写; ", i+1));
                   continue;
               }
               StringBuilder errorMsg = new StringBuilder(String.format("第%s行:", i+1));
               List<String> lineErrorMsg = Lists.newArrayList();
               boolean check = true;
               String excelName = "";
               String cloudMobileAccount = "";
               String userName = "";
               if (Objects.isNull(row.getCell(0)) || StringUtils.isEmpty(row.getCell(0).getStringCellValue())) {
                   lineErrorMsg.add("「用户名」未填写");
                   check = false;
               } else {
                   //用户名
                   excelName = ExcelUtils.getCellStringVal(row.getCell(0));
                   boolean existsUser = userRepository.exists(user.userName.eq(excelName).and(user.userStatus.eq(ProfessionalStatus.ONTHEJOB)));
                   //不存在user表
                   if (!existsUser) {
                       lineErrorMsg.add("「用户名」不存在或离职状态");
                       check = false;
                   } else {
                       Optional<User> optional = userRepository.findOne(user.userName.eq(excelName));
                       userName = optional.get().getUserName();
                       //校验用户
                       if(checkedUserNames.contains(userName)) {
                           lineErrorMsg.add("「用户名」已分配云手机账号");
                           check = false;
                       }
                   }

               }
               if (Objects.isNull(row.getCell(1)) || StringUtils.isEmpty(row.getCell(1).getStringCellValue())) {
                   lineErrorMsg.add("「云手机账号」未填写");
                   check = false;
               } else {
                   //云手机账号
                   cloudMobileAccount = ExcelUtils.getCellStringVal(row.getCell(1));
                   //判断空格
                   if(!isValidStr(cloudMobileAccount)){
                       lineErrorMsg.add("「云手机账号」格式错误");
                       check = false;
                   }
                   //校验云手机账号
                   if(checkedMobileAccounts.contains(cloudMobileAccount)) {
                       lineErrorMsg.add("「云手机账号」已分配至其余ARES用户");
                       check = false;
                   }
               }

               if(check) {
                   needAddMap.put(userName, cloudMobileAccount);
               } else {
                   errorList.add(errorMsg.append(String.join(", ", lineErrorMsg)).append(";").toString());
               }
           }else {
               //该行为空
               errorList.add(String.format("第%s行:「用户名」未填写，「云手机账号」未填写", i+1));
           }
       }
       log.info("校验不通过行数：{}", errorList);
       Map<String, Object> map = Maps.newHashMap();
       if(CollectionUtils.isNotEmpty(errorList)) {
           map.put("status", "checkError");
           map.put("message", errorList);
           return ResponseEntity.ok(map);
       }
       for (Map.Entry<String, String> needAdd : needAddMap.entrySet()) {
           addCloudMobileAccount(needAdd.getKey(), needAdd.getValue(), userModel.getUserName());
       }
       map.put("status", "success");
       return ResponseEntity.ok(map);
    }

    /**
     * 判断云手机账号是否正常
     * @param str 云手机账号
     * @return 返回是否正常
     */
    public boolean isValidStr(String str) {
        if (str == null || str.length() > 100) {
            return false;
        }
        String pattern = "^[a-zA-Z0-9\\p{Punct}]+$";
        return Pattern.matches(pattern, str);
    }


    /**
     * 导入移动账户数据并移除已存在的账户
     * 该方法用于处理从云存储中下载的移动账户数据文件，读取文件内容，并移除已经存在于系统中的账户
     * 主要用于同步云存储中的账户数据，确保系统中的账户信息与云存储中的一致
     *
     * @param multipartFile 用户上传的文件，包含移动账户数据
     * @param userModel 当前操作用户的信息，用于日志记录或权限验证
     * @return 返回处理结果，包括成功或失败的信息
     * @throws IOException 如果文件读取过程中发生错误
     */
    public ResponseEntity importRemoveCloudMobileAccount(MultipartFile multipartFile, UserModel userModel) throws IOException {
        Workbook workbook = null;
        String fileName = multipartFile.getOriginalFilename();
        List<String> errorList = new ArrayList<>();
        try {
            if (fileName.endsWith(XLSX)) {
                workbook = new XSSFWorkbook(multipartFile.getInputStream());
            } else {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "请上传xlsx格式文件！");
            }
        } catch (Exception e) {
            log.error("importRemoveCloudMobileAccount，云手机账号校验失败", e);
            if (e instanceof CjjClientException) {
                throw e;
            }
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "云手机账号校验失败！");
        }
        Sheet sheet = workbook.getSheet("Sheet1");
        int rowNum = sheet.getLastRowNum();
        Integer maxNum = IMPORT_MAX_SIZE + 1;
        if (rowNum > maxNum) {
            errorList.add("文件内记录不能超过"+IMPORT_MAX_SIZE+"条");
            Map<String, Object> map = Maps.newHashMap();
            if(CollectionUtils.isNotEmpty(errorList)) {
                map.put("status", "checkError");
                map.put("message", errorList);
                return ResponseEntity.ok(map);
            }
        }
        if(rowNum < 2){
            errorList.add("文件内空记录");
            Map<String, Object> map = Maps.newHashMap();
            if(CollectionUtils.isNotEmpty(errorList)) {
                map.put("status", "checkError");
                map.put("message", errorList);
                return ResponseEntity.ok(map);
            }
        }
        List<String> userNames = Lists.newArrayList();
        Set<String> repeatUserNames = Sets.newHashSet();
        // check repeat
        for (int i = 2; i < rowNum + 1; i++) {
            if (Objects.nonNull(sheet.getRow(i))) {
                if(Objects.nonNull(sheet.getRow(i).getCell(0))) {
                    String userName = ExcelUtils.getCellStringVal(sheet.getRow(i).getCell(0));
                    if (StringUtils.isNotEmpty(userName)) {
                        if (userNames.contains(userName)) {
                            repeatUserNames.add(userName);
                        } else {
                            userNames.add(userName);
                        }
                    }
                }
            }
        }
        if(CollectionUtils.isNotEmpty(repeatUserNames)) {
            errorList.add("用户名重复: " + String.join("、", repeatUserNames));
        }
        // check 用户账号是否已分配过
        List<PlcCloudMobileAccount> checkUserNameAccounts = plcCloudMobileAccountRepository.selectByStaffUserNames(userNames, DeleteStatus.NO.getCode());
        List<String> checkedUserNames = Lists.newArrayList();
        if(CollectionUtils.isNotEmpty(checkUserNameAccounts)) {
            checkedUserNames.addAll(checkUserNameAccounts.stream().map(PlcCloudMobileAccount::getStaffUserName).collect(Collectors.toList()));
        }
        List<String> needRemoveUsers = Lists.newArrayList();
        // 开始解析
        for (int i = 2; i < rowNum + 1; i++) {
            Row row = sheet.getRow(i);
            if (Objects.nonNull(row)) {
                if (Objects.isNull(row.getCell(0)) || StringUtils.isEmpty(row.getCell(0).getStringCellValue())) {
                    errorList.add(String.format("第%s行:「用户名」未填写", i+1));
                    continue;
                }
                //用户名
                String userName = ExcelUtils.getCellStringVal(row.getCell(0));
                boolean existsUser = userRepository.exists(user.userName.eq(userName).and(user.userStatus.eq(ProfessionalStatus.ONTHEJOB)));
                //不存在user表
                if (!existsUser) {
                    errorList.add(String.format("第%s行:「用户名」不存在或离职状态", i+1));
                    continue;
                }
                Optional<User> optional = userRepository.findOne(user.userName.eq(userName));
                //校验用户
                if(!checkedUserNames.contains(optional.get().getUserName())) {
                    errorList.add(String.format("第%s行:「用户名」未分配云手机账号", i+1));
                }
                needRemoveUsers.add(optional.get().getUserName());
            }else {
                //该行为空
                errorList.add(String.format("第%s行: 空记录", i+1));
            }
        }
        log.info("校验不通过行数：{}", errorList);
        Map<String, Object> map = Maps.newHashMap();
        if(CollectionUtils.isNotEmpty(errorList)) {
            map.put("status", "checkError");
            map.put("message",errorList);
            return ResponseEntity.ok(map);
        }
        for (String needRemove : needRemoveUsers) {
            remove(needRemove, userModel.getUserName());
        }
        map.put("status", "success");
        return ResponseEntity.ok(map);
    }


    /**
     * 根据请求执行关机或重启操作
     *
     * 此方法接收一个关机或重启的请求对象，以及一个用户模型对象，用于执行相应的操作
     * 它根据请求中的参数决定是关机还是重启，并将操作的结果封装在CommonResult中返回
     *
     * @param shutDownOrRestartReq 包含关机或重启请求的参数
     * @param userModel 执行操作的用户信息
     * @return 返回一个CommonResult对象，包含操作结果的信息
     */
    public CommonResult shutdownOrRestart(ShutDownOrRestartReq shutDownOrRestartReq, UserModel userModel) {
        // check 用户账号是否已分配过
        PlcCloudMobileAccount userAccount = plcCloudMobileAccountRepository.selectByStaffUserName(userModel.getUserName(), DeleteStatus.NO.getCode());
        if(userAccount == null) {
            log.warn("CloudMobileAccountService.shutdownOrRestart fail cause by user not bind cloud mobile account, request:{}", userModel.getUserName());
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"未绑定云手机账号，请联系运营");
        }

        ResultDto<WorkPhoneDeviceInfo> workPhoneDeviceInfoResultDto = cloudWorkPhoneFeignClient.getDeviceInfo(userAccount.getMobileAccount());
        if(Objects.isNull(workPhoneDeviceInfoResultDto.getData()) || StringUtils.isBlank(workPhoneDeviceInfoResultDto.getData().getDeviceId())){
            throw new CjjClientException(1000201,"您的云手机已经解绑，请联系管理员！");
        }
        // 获取设备ID
        String deviceId = workPhoneDeviceInfoResultDto.getData().getDeviceId();
        Map<String, Object> facts=new HashMap<>();
        Map<String,String> outPut=new HashMap<>();
        RunBizFlowReq request=new RunBizFlowReq();
        facts.put("operator",userModel.getUserName());
        facts.put("workPhoneNumber", StringUtils.EMPTY);
        facts.put("deviceId",deviceId);
        facts.put("operatTime", DateUtils.convert2Str(new Date(),DateUtils.YMDHMS2));
        facts.put("reason", shutDownOrRestartReq.getReason());
        facts.put("workPhoneOpType", shutDownOrRestartReq.getWorkPhoneOpType());
        request.setFacts(facts);
        String bizKey=configs.getWorkPphoneShutdownRestartKey();
        if(StringUtils.isBlank(bizKey)){
            throw new CjjClientException(1000201,"未配置执行流程Key！请联系管理员");
        }
        request.setBizKey(bizKey);
        String uuid= UUID.randomUUID().toString();
        request.setBizSerial(uuid);
        request.setTenant(Tenant.SHUHE.getCode());
        request.setUid(uuid);
        RunBizFlowResp runBizFlowResp=null;
        try {
            log.info("云手机关机重启策略请求参数param:{}",request);
            runBizFlowResp=collectionengineFeignClient.runBizFlow(request);
            log.info("云手机关机重启策略请求result:{}",runBizFlowResp);
        } catch (Exception e) {
            log.error("error", e);
            throw new CjjClientException(1000202,"关机或者重启决策异常");
        }
        if (runBizFlowResp != null && runBizFlowResp.getCode()==200 && Objects.nonNull(runBizFlowResp.getFacts()) && Objects.nonNull(runBizFlowResp.getFacts().get("OUTPUT"))) {
            outPut=(Map<String,String>)runBizFlowResp.getFacts().get("OUTPUT");
            if(outPut.get("workPhoneExecResult").equals("N")){
                //执行未通过，不允许关机或者重启，返回结果
                throw new CjjClientException(Integer.valueOf(outPut.get("workPhoneExecCode")),outPut.get("workPhoneExecMsg"));
            }else{
                //执行通过，填加关机重启记录
                PlcMobileOperationLog plcMobileOperationLog=this.buildOperateLog(shutDownOrRestartReq,userModel,deviceId);
                plcMobileOperationLog.setMobileNumber(StringUtils.EMPTY);
                // 可以关机或者重启，发起审批流程
                ApplyCategory applyCategory = ApplyCategory.CLOUD_MOBILE_SHUTDOWN_OR_RESTART;
                CaseApplyRecordCommonRequest caseApplyRecordCommonRequest = new CaseApplyRecordCommonRequest();
                caseApplyRecordCommonRequest.setApplyCategory(applyCategory);
                caseApplyRecordCommonRequest.setApplyCategoryType("4");
                caseApplyRecordCommonRequest.setApplyDescription(shutDownOrRestartReq.getReason());
                ApplyResponse applyResponse = caseApplyRecordService.createApproval(caseApplyRecordCommonRequest, userModel);
                String applyNo = applyResponse.getApplyNo();
                plcMobileOperationLog.setApplyNo(applyNo);
                plcMobileOperationLog.setCreatedAt(new Date());
                plcMobileOperationLog.setUpdatedAt(new Date());
                plcMobileOperationLogRepository.save(plcMobileOperationLog);
                log.info("用户成功提交云手机关机重启申请,applyNo={}", applyResponse.getApplyNo());
                caseApplyRecordService.tryAutoApprove(applyNo, applyCategory, userModel);
                log.info("用户成功提交云手机关机重启申请,applyNo={}", applyResponse.getApplyNo());
                return new CommonResult(Boolean.TRUE,200,applyNo);
            }
        }
        return null;
    }

    /**
     * 构建操作日志
     * 该方法用于创建一个操作日志对象，记录用户关闭或重启设备的请求
     *
     * @param shutDownOrRestartReq 关闭或重启请求对象，包含操作请求的相关信息
     * @param userModel 用户模型对象，包含请求操作的用户信息
     * @param deviceId 设备ID，标识用户操作的目标设备
     * @return 返回一个构建好的PlcMobileOperationLog对象，表示操作日志
     */
    public PlcMobileOperationLog  buildOperateLog(ShutDownOrRestartReq shutDownOrRestartReq,UserModel userModel,String deviceId){
        PlcMobileOperationLog plcMobileOperationLog=new PlcMobileOperationLog();
        plcMobileOperationLog.setBizId(UUID.randomUUID().toString());
        plcMobileOperationLog.setOperatorId(userModel.getUserId());
        plcMobileOperationLog.setChannel("CLOUD");
        plcMobileOperationLog.setDeviceId(deviceId);
        plcMobileOperationLog.setOperatorUserName(userModel.getUserName());
        plcMobileOperationLog.setReason(shutDownOrRestartReq.getReason());
        plcMobileOperationLog.setStatus(WorkPhoneOperateStatus.INIT.name());
        plcMobileOperationLog.setSupplier("AOCHUANG_CLOUD");
        plcMobileOperationLog.setType(shutDownOrRestartReq.getWorkPhoneOpType());
        return plcMobileOperationLog;
    }



    /**
     * 短信封卡测试
     * @param simSendMsgReq 请求参数
     * @param userModel 用户模型对象，包含发送者用户的相关信息
     */
    public void simSendSms(SimSendMsgReq simSendMsgReq, UserModel userModel){
        // 不校验是否有云手机账号与设备号， 靠策略返回手机号
        String uid = "workphonetester";
        //调策略
        Map<String, Object> facts=new HashMap<>();
        RunBizFlowReq request=new RunBizFlowReq();
        facts.put("uid",uid);
        facts.put("time",DateUtils.convert2Str(new Date(),DateUtils.YMDHMS2));
        facts.put("cuiShouOperator",userModel.getUserName());
        facts.put("mob", StringUtils.EMPTY);
        facts.put("phone", StringUtils.EMPTY);
        facts.put("test_type", WpTestScene.SIM.name());
        facts.put("test_content", WpTestType.SMS.name());
        facts.put("sms_num", plcWorkPhoneSuspendRecordRepository.countWpByOperatorIdAndSceneType(userModel.getUserId(),WpTestScene.SIM.name(), WpTestType.SMS.name()));
        facts.put("call_num", plcWorkPhoneSuspendRecordRepository.countWpByOperatorIdAndSceneType(userModel.getUserId(),WpTestScene.SIM.name(),WpTestType.CALL.name()));
        facts.put("channel", CallServiceType.AOCHUANG_CLOUD.name());
        String dnis = systemParamRepository.findParamValueByParamCode("wpSimSmsTestNo");
        String smsMsg = systemParamRepository.findParamValueByParamCode("wpSimSmsTestContent");
        request.setFacts(facts);
        String bizKey=configs.getWorkPhoneSuspendKey();
        if(StringUtils.isBlank(bizKey)){
            throw new CjjClientException(1000201,"未配置执行流程Key！请联系管理员");
        }
        request.setBizKey(bizKey);
        String uuid= ShortUUID.generateShortUuid(30);
        request.setBizSerial(uuid);
        request.setTenant(Tenant.SHUHE.getCode());
        request.setUid(uid);
        RunBizFlowResp runBizFlowResp=null;
        String simPhone = "";
        try {
            log.info("云手机封卡策略请求参数param:{}",request);
            runBizFlowResp=collectionengineFeignClient.runBizFlow(request);
            log.info("云手机封卡策略返回result:{}",runBizFlowResp);
            if("N".equals(runBizFlowResp.getFacts().get("is_allow").toString())){
                throw new CjjClientException(1000202,runBizFlowResp.getFacts().get("refuse_msg").toString());
            }
            if(Objects.isNull(runBizFlowResp.getFacts().get("sim_phone"))){
                throw new CjjClientException(1000202, "策略未输出SIM卡号码，请联系运营！");
            }
            simPhone = runBizFlowResp.getFacts().get("sim_phone").toString();
            if(StringUtils.isEmpty(simPhone)){
                throw new CjjClientException(1000202, "策略未输出SIM卡号码，请联系运营！");
            }
        } catch (CjjClientException e) {
            log.error("error", e);
            throw e;
        }catch (Exception e) {
            log.error("error", e);
            throw new CjjClientException(1000202,"云手机封卡策略异常");
        }
        //构建云手机挂起记录
        PlcWorkPhoneSuspendRecord plcWorkPhoneSuspendRecord = bulidPlcWorkPhoneSuspendRecord(userModel,simPhone);
        plcWorkPhoneSuspendRecord.setTestScene(WpTestScene.SIM.name());
        plcWorkPhoneSuspendRecord.setTestType(WpTestType.SMS.name());
        //发送短信
        WorkPhoneCloudMsgSendReq simSendMsgRequest=new WorkPhoneCloudMsgSendReq();
        simSendMsgRequest.setRecipientNumber(dnis);
        simSendMsgRequest.setUid(uid);
        simSendMsgRequest.setMsgId(uuid);
        simSendMsgRequest.setMsgContent(smsMsg);
        simSendMsgRequest.setBusinessLine("DH");
        simSendMsgRequest.setSenderNumber(simPhone);
        cloudWorkPhoneFeignClient.cloudWorkPhoneMsgSend(simSendMsgRequest);
        //落表
        plcWorkPhoneSuspendRecord.setDnis(dnis);
        plcWorkPhoneSuspendRecord.setContent(smsMsg);
        plcWorkPhoneSuspendRecord.setSupplier("AOCHUANG_CLOUD");
        plcWorkPhoneSuspendRecordRepository.save(plcWorkPhoneSuspendRecord);

    }



    /**
     * 话务封卡测试
     * 该方法用于处理模拟发送消息请求，并根据用户模型生成相应的呼叫信息
     * 主要用途是构造一个模拟的移动电话呼叫信息对象，用于后续的处理或记录
     *
     * @param simSendMsgReq 模拟发送消息请求对象，包含了请求的相关信息和参数
     * @param userModel 用户模型对象，包含了用户的相关信息和状态
     * @return 返回一个PlcCloudMobileSimCallInfo对象，该对象包含了模拟呼叫的相关信息
     */
    public PlcCloudMobileSimCallInfo simCall(SimSendMsgReq simSendMsgReq, UserModel userModel){
        // 不校验是否有云手机账号与设备号， 靠策略返回手机号
        String uid = "workphonetester";
        //调策略
        Map<String, Object> facts=new HashMap<>();
        RunBizFlowReq request=new RunBizFlowReq();
        facts.put("uid",uid);
        facts.put("time",DateUtils.convert2Str(new Date(),DateUtils.YMDHMS2));
        facts.put("cuiShouOperator",userModel.getUserName());
        facts.put("mob", StringUtils.EMPTY);
        facts.put("phone", StringUtils.EMPTY);
        facts.put("test_type", WpTestScene.SIM.name());
        facts.put("test_content", WpTestType.CALL.name());
        facts.put("sms_num", plcWorkPhoneSuspendRecordRepository.countWpByOperatorIdAndSceneType(userModel.getUserId(),WpTestScene.SIM.name(), WpTestType.SMS.name()));
        facts.put("call_num", plcWorkPhoneSuspendRecordRepository.countWpByOperatorIdAndSceneType(userModel.getUserId(),WpTestScene.SIM.name(),WpTestType.CALL.name()));
        facts.put("channel", CallServiceType.AOCHUANG_CLOUD.name());
        String dnis = simSendMsgReq.getPhone();
        facts.put("dnis", dnis);
        request.setFacts(facts);
        String bizKey=configs.getWorkPhoneSuspendKey();
        if(StringUtils.isBlank(bizKey)){
            throw new CjjClientException(1000201,"未配置执行流程Key！请联系管理员");
        }
        request.setBizKey(bizKey);
        String uuid= ShortUUID.generateShortUuid(30);
        request.setBizSerial(uuid);
        request.setTenant(Tenant.SHUHE.getCode());
        request.setUid(uid);
        RunBizFlowResp runBizFlowResp=null;
        String simPhone = "";
        String linePrefixNumber = "";
        String callingNumber = "";
        String businessCode = "";
        try {
            log.info("云手机封卡策略请求参数param:{}",request);
            runBizFlowResp=collectionengineFeignClient.runBizFlow(request);
            log.info("云手机封卡策略返回result:{}",runBizFlowResp);
            if("N".equals(runBizFlowResp.getFacts().get("is_allow").toString())){
                throw new CjjClientException(1000202,runBizFlowResp.getFacts().get("refuse_msg").toString());
            }
            if(Objects.isNull(runBizFlowResp.getFacts().get("sim_phone")) || Objects.isNull(runBizFlowResp.getFacts().get("line_prefix_number"))
            || Objects.isNull(runBizFlowResp.getFacts().get("business_code")) ){
                throw new CjjClientException(1000202, "策略未输出线路前缀号/SIM卡号码，请联系运营！");
            }
            simPhone = runBizFlowResp.getFacts().get("sim_phone").toString();
            linePrefixNumber = runBizFlowResp.getFacts().get("line_prefix_number").toString();
            callingNumber = runBizFlowResp.getFacts().get("sim_phone").toString();
            businessCode = runBizFlowResp.getFacts().get("business_code").toString();
            if(StringUtils.isEmpty(simPhone) || StringUtils.isEmpty(linePrefixNumber)
                    || StringUtils.isEmpty(businessCode) || StringUtils.isEmpty(callingNumber)){
                throw new CjjClientException(1000202, "策略未输出线路前缀号/SIM卡号码，请联系运营！");
            }
        } catch (CjjClientException e) {
            log.error("error", e);
            throw e;
        }catch (Exception e) {
            log.error("error", e);
            throw new CjjClientException(1000202,"云手机封卡策略异常");
        }
        //构建云手机挂起记录
        PlcWorkPhoneSuspendRecord plcWorkPhoneSuspendRecord = bulidPlcWorkPhoneSuspendRecord(userModel,simPhone);
        plcWorkPhoneSuspendRecord.setTestScene(WpTestScene.SIM.name());
        plcWorkPhoneSuspendRecord.setTestType(WpTestType.CALL.name());
        plcWorkPhoneSuspendRecord.setDnis(dnis);
        plcWorkPhoneSuspendRecord.setContent(StringUtils.EMPTY);
        plcWorkPhoneSuspendRecord.setSupplier("AOCHUANG_CLOUD");
        plcWorkPhoneSuspendRecordRepository.save(plcWorkPhoneSuspendRecord);
        String virtualCode = linePrefixNumber + '-' + plcCallRecordServer.numberVirtualCode(dnis);
        //返回前端调用亿讯电话数据
        String callId="test"+ ShortUUID.generateCallId();
        return new PlcCloudMobileSimCallInfo(callId, callingNumber, virtualCode, businessCode);
    }




    /**
     * 根据用户模型和手机号码构建电话暂停使用记录
     * 该方法主要用于当用户暂停使用工作手机时，根据用户的详细信息和手机号码，
     * 创建并返回一个电话暂停使用记录对象，以便于记录和追踪用户手机使用情况
     *
     * @param userModel 用户模型，包含用户的各种详细信息，如姓名、工号等
     * @param simPhone  用户所使用的工作手机的SIM卡号码
     * @return 返回一个构建好的PlcWorkPhoneSuspendRecord对象，表示电话暂停使用记录
     */
    public PlcWorkPhoneSuspendRecord bulidPlcWorkPhoneSuspendRecord(UserModel userModel, String simPhone){
        PlcWorkPhoneSuspendRecord plcWorkPhoneSuspendRecord = new PlcWorkPhoneSuspendRecord();
        plcWorkPhoneSuspendRecord.setOperatorId(userModel.getUserId());
        plcWorkPhoneSuspendRecord.setAni(simPhone);
        plcWorkPhoneSuspendRecord.setSendTime(DateUtil.offsetSecond(new Date(),-10).toJdkDate());
        plcWorkPhoneSuspendRecord.setDeviceId(StringUtils.EMPTY);
        plcWorkPhoneSuspendRecord.setMobileAccount(StringUtils.EMPTY);
        return plcWorkPhoneSuspendRecord;
    }


    /**
     * 根据用户模型获取模板发送列表。
     *
     * 该方法通过接收一个用户模型对象，来查询并返回特定用户的模板发送列表。用户模型包含了用于查询的必要信息。
     * 主要用于在系统中检索用户特定模板的发送历史或记录，以便用户可以查看或管理他们的模板发送情况。
     *
     * @param userModel 用户模型对象，包含用于查询的用户特定信息。
     * @return 返回一个模板发送列表响应对象的列表，每个对象代表了一次模板的发送记录。
     */
    public List<TmpltSendListResponse> tmpltSendList(UserModel userModel){
        List<PlcWorkPhoneSuspendRecord> list =  plcWorkPhoneSuspendRecordRepository.getWpByOperatorIdAndTmplt(userModel.getUserId(),CallServiceType.AOCHUANG_CLOUD.name());
        List<TmpltSendListResponse> responseList = new ArrayList<>();

        if(list != null && list.size() > 0){
            for(PlcWorkPhoneSuspendRecord record : list){
                TmpltSendListResponse response = new TmpltSendListResponse();
                response.setAni(PrivacyUtil.encryptMobile(record.getAni()));
                response.setContent(record.getContent());
                response.setCreatedAt(record.getSendTime());
                response.setDnis(PrivacyUtil.encryptMobile(record.getDnis()));
                response.setTspType(WpTspType.valueOf(record.getTspType()).getValue());
                responseList.add(response);
            }
        }
        return responseList;
    }



    /**
     * 查询模板接收列表
     *
     * @param userModel 用户信息模型，用于指定查询的用户
     * @return 返回模板接收列表的响应数据
     */
    public List<TmpltReceiveListResponse> tmpltReceiveList(UserModel userModel){
        List<PlcWorkPhoneSuspendRecord> list =  plcWorkPhoneSuspendRecordRepository.getWpByOperatorIdAndTmplt(userModel.getUserId(),CallServiceType.AOCHUANG_CLOUD.name());
        List<TmpltReceiveListResponse> tmpltReceiveListResponses = new ArrayList<>();
        if(CollectionUtils.isEmpty(list)){
            return tmpltReceiveListResponses;
        }
        List<String> anis = list.stream().map(PlcWorkPhoneSuspendRecord::getAni).collect(Collectors.toList());
        List<String> dniss = list.stream().map(PlcWorkPhoneSuspendRecord::getDnis).collect(Collectors.toList());
        MsgInfoReq msgInfoReq = new MsgInfoReq();
        msgInfoReq.setDnis(dniss);
        msgInfoReq.setAnis(anis);
        cn.caijiajia.collectioncore.common.resp.ResultDto<List<PcPhoneMsgResp>> resultDto = workPhoneFeignClient.getPhoneMsgList(msgInfoReq);
        if(resultDto.getCode() != 200||CollectionUtils.isEmpty(resultDto.getData())){
            return tmpltReceiveListResponses;
        }
        resultDto.getData().stream().forEach(pcPhoneMsgResp -> {
            TmpltReceiveListResponse tmpltReceiveListResponse = new TmpltReceiveListResponse();
            tmpltReceiveListResponse.setReceiveDate(DateUtil.date(pcPhoneMsgResp.getSendOrReceiveDate()).toJdkDate());
            tmpltReceiveListResponse.setAni(PrivacyUtil.encryptMobile(pcPhoneMsgResp.getPhone()));
            tmpltReceiveListResponse.setContent(pcPhoneMsgResp.getMsgContent());
            tmpltReceiveListResponse.setDnis(PrivacyUtil.encryptMobile(pcPhoneMsgResp.getDevicePhone()));
            tmpltReceiveListResponses.add(tmpltReceiveListResponse);
        });

        return tmpltReceiveListResponses;
    }


    /**
     * 封卡模板消息的方法。
     *
     * 该方法用于根据提供的模板消息请求和用户模型信息，发送模板消息。
     * 具体实现逻辑包括但不限于：验证用户信息的合法性，组装消息模板，调用消息发送接口等。
     *
     * @param tmpltSendMsgReq 模板消息请求对象，包含发送模板消息所需的具体信息。
     * @param userModel 用户模型对象，提供接收消息的用户相关信息。
     */
    public void tmpltSendMsg(TmpltSendMsgReq tmpltSendMsgReq, UserModel userModel){


        String simPhone="";
        String uid = "workphonetester";
        //调策略
        Map<String, Object> facts=new HashMap<>();
        RunBizFlowReq request=new RunBizFlowReq();
        facts.put("uid",uid);
        facts.put("time",DateUtils.convert2Str(new Date(),DateUtils.YMDHMS2));
        facts.put("cuiShouOperator",userModel.getUserName());
//        facts.put("mob", mobileAccount.getMobileAccount());
//        facts.put("phone", mobileAccount.getMobileNumber());
        facts.put("test_type", WpTestScene.TMPLT.name());
        facts.put("test_content", WpTestType.SMS.name());
        facts.put("provider", tmpltSendMsgReq.getTspType());
        facts.put("sms_scene", tmpltSendMsgReq.getScene());
        facts.put("sms_num", plcWorkPhoneSuspendRecordRepository.countWpByOperatorIdAndSceneType(userModel.getUserId(),WpTestScene.TMPLT.name(), WpTestType.SMS.name()));
        facts.put("call_num", plcWorkPhoneSuspendRecordRepository.countWpByOperatorIdAndSceneType(userModel.getUserId(),WpTestScene.SIM.name(),WpTestType.CALL.name()));
        facts.put("channel", CallServiceType.AOCHUANG_CLOUD.name());


        String dnis = "";
        String smsMsg=tmpltSendMsgReq.getContent();
        facts.put("sms_msg",smsMsg);

        if(tmpltSendMsgReq.getTspType().equals(WpTspType.CMCC.name())){
            dnis = systemParamRepository.findParamValueByParamCode("wpSmsTmplMobile");
        }else if(tmpltSendMsgReq.getTspType().equals(WpTspType.CT.name())){
            dnis = systemParamRepository.findParamValueByParamCode("wpSmsTmplTelecom");
        }else if(tmpltSendMsgReq.getTspType().equals(WpTspType.CU.name())){
            dnis = systemParamRepository.findParamValueByParamCode("wpSmsTmplUnicom");
        }else{
            return;
        }


        request.setFacts(facts);
        String bizKey=configs.getWorkPhoneSuspendKey();
        if(StringUtils.isBlank(bizKey)){
            throw new CjjClientException(1000201,"未配置执行流程Key！请联系管理员");
        }
        request.setBizKey(bizKey);
        String uuid= UUID.randomUUID().toString();
        request.setBizSerial(uuid);
        request.setTenant(Tenant.SHUHE.getCode());
        request.setUid(uid);
        RunBizFlowResp runBizFlowResp=null;
        try {
            log.info("云手机封卡策略请求参数param:{}",request);
            runBizFlowResp=collectionengineFeignClient.runBizFlow(request);
            log.info("云手机封卡策略返回result:{}",runBizFlowResp);
            if("N".equals(runBizFlowResp.getFacts().get("is_allow").toString())){
                throw new CjjClientException(1000202,runBizFlowResp.getFacts().get("refuse_msg").toString());
            }
            if(Objects.isNull(runBizFlowResp.getFacts().get("sim_phone"))||StringUtils.isBlank(runBizFlowResp.getFacts().get("sim_phone").toString())){
                throw new CjjClientException(1000202, "策略未输出SIM卡号码，请联系运营！");
            }else{
                simPhone=runBizFlowResp.getFacts().get("sim_phone").toString();
            }
        } catch (CjjClientException e) {
            log.error("error", e);
            throw e;
        }catch (Exception e) {
            log.error("error", e);
            throw new CjjClientException(1000202,"工作手机封卡策略异常");
        }


        //构建工作手机挂起记录
        PlcWorkPhoneSuspendRecord plcWorkPhoneSuspendRecord = bulidPlcWorkPhoneSuspendRecord(userModel,simPhone);
        plcWorkPhoneSuspendRecord.setTestScene(WpTestScene.TMPLT.name());
        plcWorkPhoneSuspendRecord.setTestType(WpTestType.SMS.name());
        plcWorkPhoneSuspendRecord.setTspType(tmpltSendMsgReq.getTspType());
        plcWorkPhoneSuspendRecord.setSmsScene(tmpltSendMsgReq.getScene());
        plcWorkPhoneSuspendRecord.setSupplier("AOCHUANG_CLOUD");



        //发送短信
        String tuid = IdUtil.fastSimpleUUID();
        WorkPhoneCloudMsgSendReq wrequest = new WorkPhoneCloudMsgSendReq();
        wrequest.setBusinessLine("DH");
        wrequest.setMsgId(tuid);
        wrequest.setSenderNumber(simPhone);
        wrequest.setRecipientNumber(dnis);
        wrequest.setMsgContent(smsMsg);
        wrequest.setUid(tuid);
        cloudWorkPhoneFeignClient.cloudWorkPhoneMsgSend(wrequest);

        //落表
        plcWorkPhoneSuspendRecord.setDnis(dnis);
        plcWorkPhoneSuspendRecord.setContent(smsMsg);
        plcWorkPhoneSuspendRecordRepository.save(plcWorkPhoneSuspendRecord);

    }

}
