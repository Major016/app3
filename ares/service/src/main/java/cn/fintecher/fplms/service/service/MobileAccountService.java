package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.OperateType;
import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.MobileAccount;
import cn.fintecher.fplms.entity.managentment.MobileAccountLog;
import cn.fintecher.fplms.entity.managentment.QMobileAccountLog;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.MobileAccountConfig;
import cn.fintecher.fplms.service.model.request.CreateMobileAccountRequest;
import cn.fintecher.fplms.service.model.request.ModifyMobileAccountRequest;
import cn.fintecher.fplms.service.model.request.QueryMobileAccountRequest;
import cn.fintecher.fplms.service.model.response.MobileAccountResponse;
import cn.fintecher.fplms.service.model.response.PageResponse;
import cn.fintecher.fplms.service.repository.MobileAccountLogRepository;
import cn.fintecher.fplms.service.repository.MobileAccountRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.ExcelUtils;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static cn.fintecher.fplms.entity.managentment.QMobileAccount.mobileAccount1;
import static cn.fintecher.fplms.entity.managentment.QUser.user;

/**
 * @author ydeng
 * @version 1.0
 * @date 2021/9/19 23:30
 */
@Service
@Slf4j
public class MobileAccountService {

    private static final Logger logger = LoggerFactory.getLogger(MobileAccountService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MobileAccountRepository mobileAccountRepository;

    @Autowired
    private MobileAccountLogRepository mobileAccountLogRepository;

    private boolean isAllFiltersEmpty(QueryMobileAccountRequest request) {
        return org.apache.commons.lang3.StringUtils.isBlank(request.getStaffNumber())
                && org.apache.commons.lang3.StringUtils.isBlank(request.getStaffRealName())
                && org.apache.commons.lang3.StringUtils.isBlank(request.getStaffUserName());
    }

    private void validateSimPhones(String sim1, String sim2, String staffUserName) {
        // 至少需要一个卡槽的手机号
        if (org.apache.commons.lang3.StringUtils.isBlank(sim1) && org.apache.commons.lang3.StringUtils.isBlank(sim2)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "卡槽1和卡槽2至少需要填写一个手机号！");
        }
        // 两个卡槽手机号不能相同
        if (org.apache.commons.lang3.StringUtils.isNotBlank(sim1) && org.apache.commons.lang3.StringUtils.isNotBlank(sim2)
                && org.apache.commons.lang3.StringUtils.equals(sim1, sim2)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "两个卡槽手机号不能相同，请检查！");
        }

        // 检查同一用户内的号码冲突（新输入的号码不能与现有的号码重复）
        if (org.apache.commons.lang3.StringUtils.isNotBlank(staffUserName)) {
            Optional<MobileAccount> existingAccount = mobileAccountRepository.findOne(
                mobileAccount1.staffUserName.eq(staffUserName).and(mobileAccount1.isDeleted.isFalse())
            );
            if (existingAccount.isPresent()) {
                MobileAccount account = existingAccount.get();
                // 检查新的sim1是否与现有的sim2相同
                if (org.apache.commons.lang3.StringUtils.isNotBlank(sim1) &&
                        org.apache.commons.lang3.StringUtils.equals(sim1, account.getMobileNumber2())) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "两个卡槽手机号不能相同，请检查！");
                }
                // 检查新的sim2是否与现有的sim1相同
                if (org.apache.commons.lang3.StringUtils.isNotBlank(sim2) &&
                        org.apache.commons.lang3.StringUtils.equals(sim2, account.getMobileNumber())) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "两个卡槽手机号不能相同，请检查！");
                }
            }
        }
    }

    private String normalizeSimPhone(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    @Autowired
    private Configs configs;

    private static final String XLS = "xls";
    private static final String XLSX = "xlsx";
    public static final String REGEX_MOBILE = "1\\d{10}";


    public Object getMobileAccountsPage(QueryMobileAccountRequest queryMobileAccountRequest, Integer pageNumber, Integer pageSize) {
        pageNumber = Objects.isNull(pageNumber) ? 0 : pageNumber;
        pageSize = Objects.isNull(pageSize) ? 10 : pageSize;
        Sort sort = new Sort(Sort.Direction.DESC, "updatedAt");
        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);

        PageResponse empty = PageResponse.builder()
                .data(CollectionUtils.EMPTY_COLLECTION)
                .total(0L).build();

        // 查询用户
        List<String> userNames = null;
        if (CollectionUtils.isNotEmpty(queryMobileAccountRequest.getStaffUserNames())) {
            // 批量查询模式：直接使用提供的用户名列表
            userNames = queryMobileAccountRequest.getStaffUserNames();
        } else if (!isAllFiltersEmpty(queryMobileAccountRequest)) {
            // 单个查询模式：只有当至少有一个过滤条件不为空时才查询用户
            userNames = userRepository.findUserNamesByCondition(queryMobileAccountRequest.getStaffNumber(),
                    queryMobileAccountRequest.getStaffRealName(),
                    queryMobileAccountRequest.getStaffUserName());
        }
        // 如果所有过滤条件都为空，userNames保持为null（表示查询所有用户）

        // 只有当明确指定了过滤条件但无匹配结果时才返回空
        if (userNames != null && CollectionUtils.isEmpty(userNames)) {
            return empty;
        }
        BooleanBuilder booleanBuilder = queryMobileAccountRequest.generateQueryBuilder(userNames);
        // 查询手机账号
        Page<MobileAccount> mobileAccountsPage = mobileAccountRepository.findAll(booleanBuilder, pageable);
        List<MobileAccount> content = mobileAccountsPage.getContent();
        if (CollectionUtils.isEmpty(content)) {
            return empty;
        }

        // 批量查询用户信息，避免N+1查询
        List<String> staffUserNames = content.stream()
                .map(MobileAccount::getStaffUserName)
                .collect(Collectors.toList());
        List<User> users = userRepository.findByUserNameIn(staffUserNames);
        Map<String, User> userMap = users.stream()
                .collect(Collectors.toMap(User::getUserName, u -> u));

        List<MobileAccountResponse> mobileAccountResponses = new ArrayList<>();
        for (MobileAccount mobileAccount : content) {
            // 封装数据
            MobileAccountResponse mobileAccountResponse = new MobileAccountResponse();
            BeanUtils.copyProperties(mobileAccount, mobileAccountResponse);
            // 从缓存的用户Map中获取员工信息
            User userInfo = userMap.get(mobileAccount.getStaffUserName());
            if (userInfo != null) {
                mobileAccountResponse.setStaffRealName(userInfo.getRealName());
                mobileAccountResponse.setStaffNumber(userInfo.getEmployeeNumber());
            }
            mobileAccountResponses.add(mobileAccountResponse);
        }
        // 封装数据
        return PageResponse.builder()
                .data(mobileAccountResponses)
                .total(mobileAccountsPage.getTotalElements()).build();
    }

    public void saveMobileAccount(CreateMobileAccountRequest createMobileAccountRequest, UserModel userModel) {
        //校验手机供应商
        List<String> mobileSuppliers = getMobileSuppliers();
        // 校验手机供应商
        boolean contains = mobileSuppliers.contains(createMobileAccountRequest.getMobileSupplier());
        if(!contains){
            log.warn("【手机账号配置】手机供应商不存在 {}", createMobileAccountRequest.getMobileSupplier());
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "手机供应商不存在");
        }
        // 校验员工用户名
        boolean existsUser = userRepository.exists(user.userName.eq(createMobileAccountRequest.getStaffUserName()).and(user.userStatus.eq(ProfessionalStatus.ONTHEJOB)));
        if (!existsUser) {
            log.warn("【手机账号配置】该用户名不存在 {}", createMobileAccountRequest.getStaffUserName());
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "用户名不存在");
        }
        // 校验手机账号
        boolean existsMobileAccount = mobileAccountRepository.exists(mobileAccount1.staffUserName.eq(createMobileAccountRequest.getStaffUserName()).and(mobileAccount1.isDeleted.isFalse()));
        if (existsMobileAccount) {
            log.warn("【手机账号配置】该用户手机账号已存在 {}", createMobileAccountRequest.getStaffUserName());
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该用户手机账号已存在");
        }
        // 校验卡槽手机号唯一性
        validateSimPhones(createMobileAccountRequest.getMobileNumber(), createMobileAccountRequest.getMobileNumber2(), createMobileAccountRequest.getStaffUserName());
        // 查询手机账号（包括已删除的记录）
        Optional<MobileAccount> one = mobileAccountRepository.findOne(mobileAccount1.staffUserName.eq(createMobileAccountRequest.getStaffUserName()));
        MobileAccount mobileAccount = new MobileAccount();
        BeanUtils.copyProperties(createMobileAccountRequest, mobileAccount);
        if (one.isPresent()) {
            mobileAccount.setId(one.get().getId());
        }
        if (mobileAccount.getCurrentSimSlot() == null) {
            mobileAccount.setCurrentSimSlot(1);
        }
        mobileAccount.setMobileNumber(normalizeSimPhone(createMobileAccountRequest.getMobileNumber()));
        mobileAccount.setMobileNumber2(normalizeSimPhone(createMobileAccountRequest.getMobileNumber2()));
        mobileAccount.setCreatedBy(userModel.getUserName());
        mobileAccount.setUpdatedBy(userModel.getUserName());
        mobileAccount.setCreatedAt(new Date());
        mobileAccount.setUpdatedAt(new Date());
        mobileAccount.setIsDeleted(false);
        MobileAccount savedMobileAccount = mobileAccountRepository.save(mobileAccount);
        MobileAccountLog mobileAccountLog = new MobileAccountLog();
        BeanUtils.copyProperties(mobileAccount, mobileAccountLog);
        mobileAccountLog.setId(null);
        mobileAccountLog.setMobileAccountId(savedMobileAccount.getId());
        mobileAccountLog.setChangeType(OperateType.CREATE);
        // 保存操作
        mobileAccountLogRepository.save(mobileAccountLog);
    }

    public MobileAccountResponse getMobileAccount(Long id) {
        // 查询手机账号
        Optional<MobileAccount> byId = mobileAccountRepository.findById(id);
        MobileAccountResponse mobileAccountResponse = new MobileAccountResponse();
        if (byId.isPresent()) {
            MobileAccount mobileAccount = byId.get();
            BeanUtils.copyProperties(mobileAccount, mobileAccountResponse);
            // 查询员工信息
            Optional<User> one = userRepository.findOne(user.userName.eq(mobileAccount.getStaffUserName()).and(user.userStatus.eq(ProfessionalStatus.ONTHEJOB)));
            if (one.isPresent()) {
                User user = one.get();
                mobileAccountResponse.setStaffRealName(user.getRealName());
                mobileAccountResponse.setStaffNumber(user.getEmployeeNumber());
            }
        }
        return mobileAccountResponse;
    }

    public void modifyMobileAccount(ModifyMobileAccountRequest modifyMobileAccountRequest, UserModel userModel) {
        //校验手机供应商
        List<String> mobileSuppliers = getMobileSuppliers();
        boolean contains = mobileSuppliers.contains(modifyMobileAccountRequest.getMobileSupplier());
        if(!contains){
            log.warn("【手机账号配置】手机供应商不存在 {}", modifyMobileAccountRequest.getMobileSupplier());
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "手机供应商不存在");
        }
        // 查询手机账号
        Optional<MobileAccount> byId = mobileAccountRepository.findById(modifyMobileAccountRequest.getId());
        if (byId.isPresent()) {
            Date date = new Date();
            MobileAccount mobileAccount = byId.get();
            validateSimPhones(modifyMobileAccountRequest.getMobileNumber(), modifyMobileAccountRequest.getMobileNumber2(), mobileAccount.getStaffUserName());
            String mobileAcc = mobileAccount.getMobileAccount();

            mobileAccount.setMobileSupplier(modifyMobileAccountRequest.getMobileSupplier());
            mobileAccount.setDeviceId(modifyMobileAccountRequest.getDeviceId());
            mobileAccount.setMobileNumber(normalizeSimPhone(modifyMobileAccountRequest.getMobileNumber()));
            mobileAccount.setMobileNumber2(normalizeSimPhone(modifyMobileAccountRequest.getMobileNumber2()));
            if (mobileAccount.getCurrentSimSlot() == null) {
                mobileAccount.setCurrentSimSlot(1);
            }
            mobileAccount.setUpdatedBy(userModel.getUserName());
            mobileAccount.setUpdatedAt(date);
            mobileAccount.setMobileAccount(modifyMobileAccountRequest.getMobileAccount());
            // 保存操作
            mobileAccountRepository.save(mobileAccount);
            MobileAccountLog mobileAccountLog = new MobileAccountLog();
            BeanUtils.copyProperties(mobileAccount, mobileAccountLog);
            mobileAccountLog.setId(null);
            mobileAccountLog.setCreatedAt(date);
            mobileAccountLog.setMobileAccountId(mobileAccount.getId());
            mobileAccountLog.setChangeType(OperateType.UPDATE);
            mobileAccountLog.setInvalidDate(DateUtils.parseDateTime("2999-12-31",DateUtils.YMD2));
            ArrayList<MobileAccountLog> mobileAccountLogs = new ArrayList<>();
            if(!org.apache.commons.lang3.StringUtils.equals(modifyMobileAccountRequest.getMobileAccount(), mobileAcc)){
                // 删除之前的记录
                Iterable<MobileAccountLog> all = mobileAccountLogRepository.findAll(QMobileAccountLog.mobileAccountLog.mobileAccountId.eq(mobileAccount.getId())
                        .and(QMobileAccountLog.mobileAccountLog.isDeleted.eq(false)));
                List<MobileAccountLog> mobileAccountLogs1 = IterableUtils.toList(all);
                mobileAccountLogs1.forEach(v -> {
                    v.setUpdatedAt(date);
                    v.setInvalidDate(date);
                    v.setIsDeleted(true);
                });
                mobileAccountLogs.addAll(mobileAccountLogs1);
            }
            mobileAccountLogs.add(mobileAccountLog);
            // 保存操作
            mobileAccountLogRepository.saveAll(mobileAccountLogs);
        } else {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该手机账号配置不存在");
        }
    }

    public List<String> getMobileSuppliers() {
        // 获取手机供应商
        MobileAccountConfig mobileAccountConfig = configs.getMobileAccountConfig();
        if (Objects.isNull(mobileAccountConfig)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "mobileAccountConfig配置不存在");
        }
        List<MobileAccountConfig.MobileSupplier> mobileSuppliers = mobileAccountConfig.getMobileSuppliers();
        return mobileSuppliers.stream().map(item -> item.getName()).collect(Collectors.toList());
    }

    public void deleteMobileAccounts(Long[] ids, UserModel userModel) {
        Iterable<MobileAccount> mobileAccounts = mobileAccountRepository.findAll(mobileAccount1.id.in(ids));
/**
        if (Objects.isNull(mobileAccounts)) {
*/
        if (IterableUtils.isEmpty(mobileAccounts)) {
            return;
        }

        // 优化：批量查询所有关联的日志而不是逐个查询
        List<Long> mobileAccountIds = IterableUtils.toList(mobileAccounts).stream()
                .map(MobileAccount::getId)
                .collect(Collectors.toList());

        // 一次性批量查询所有关联的日志
        Iterable<MobileAccountLog> allLogs = mobileAccountLogRepository.findAll(
                QMobileAccountLog.mobileAccountLog.mobileAccountId.in(mobileAccountIds)
                        .and(QMobileAccountLog.mobileAccountLog.isDeleted.eq(false))
        );
        List<MobileAccountLog> mobileAccountLogs = IterableUtils.toList(allLogs);

        Date now = new Date();

        // 优化：合并循环 - 在一次遍历中同时完成账户更新和日志创建
        List<MobileAccountLog> newLogs = new ArrayList<>();
        mobileAccounts.forEach(mobileAccount -> {
            // 更新账户属性
            mobileAccount.setIsDeleted(true);
            mobileAccount.setUpdatedAt(now);
            mobileAccount.setUpdatedBy(userModel.getUserName());
            // 清空所有手机号
            mobileAccount.setMobileNumber("");
            mobileAccount.setMobileNumber2("");

            // 创建删除日志
            MobileAccountLog mobileAccountLog = new MobileAccountLog();
            BeanUtils.copyProperties(mobileAccount, mobileAccountLog);
            mobileAccountLog.setId(null);
            mobileAccountLog.setCreatedAt(now);
            mobileAccountLog.setMobileAccountId(mobileAccount.getId());
            mobileAccountLog.setChangeType(OperateType.DELETE);
            newLogs.add(mobileAccountLog);
        });

        // 批量保存账户
        mobileAccountRepository.saveAll(mobileAccounts);

        // 标记现有日志为删除状态
        mobileAccountLogs.forEach(log -> {
            log.setUpdatedAt(now);
            log.setInvalidDate(now);
            log.setIsDeleted(true);
        });

        // 合并原有日志和新删除日志，一次性批量保存
        mobileAccountLogs.addAll(newLogs);
        mobileAccountLogRepository.saveAll(mobileAccountLogs);
    }


    public ResponseEntity importMobileAccount(MultipartFile multipartFile, UserModel userModel) {
        Workbook workbook = null;
        String fileName = multipartFile.getOriginalFilename();
        try {
            // 2003
            if (fileName.endsWith(XLS)) {
                workbook = new HSSFWorkbook(multipartFile.getInputStream());
            } else if (fileName.endsWith(XLSX)) {
                // 2007
                workbook = new XSSFWorkbook(multipartFile.getInputStream());
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("文件不是Excel文件！");
            }
        } catch (Exception e) {
            logger.error("手机账号导入失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("手机账号导入失败！");
        }
        Sheet sheet = workbook.getSheet("Sheet1");
        int rowNum = sheet.getLastRowNum();
        String userName;

        // 优化：批量收集要查询的数据，一次性查询
        List<String> userNamesToQuery = new ArrayList<>();

        for (int i = 2; i < rowNum + 1; i++) {
            Row row = sheet.getRow(i);
            if (Objects.nonNull(row)) {
                String excelName = ExcelUtils.getMobileAccountExcelCellStringVal(row.getCell(0));
                userNamesToQuery.add(excelName);
            }
        }

        // 批量查询用户
        List<User> users = userRepository.findByUserNameIn(userNamesToQuery);
        Map<String, User> userMap = users.stream().collect(Collectors.toMap(User::getUserName, u -> u));

        // 批量查询现有的MobileAccount记录（包括已删除的）
        Iterable<MobileAccount> allAccounts = mobileAccountRepository.findAll(mobileAccount1.staffUserName.in(userNamesToQuery));
        Map<String, MobileAccount> accountMap = IterableUtils.toList(allAccounts).stream()
                .collect(Collectors.toMap(MobileAccount::getStaffUserName, acc -> acc));

        // 收集待保存的账户和日志
        List<MobileAccount> accountsToSave = new ArrayList<>();
        List<MobileAccountLog> logsToSave = new ArrayList<>();
        Date now = new Date();

        for (int i = 2; i < rowNum + 1; i++) {
            Row row = sheet.getRow(i);
            if (Objects.nonNull(row) && row.getCell(0) != null) {
                String excelName = ExcelUtils.getMobileAccountExcelCellStringVal(row.getCell(0));
                User userObj = userMap.get(excelName);
                if (userObj == null) {
                    continue;
                }
                userName = userObj.getUserName();

                //手机供应商
                String mobileSupplier = ExcelUtils.getMobileAccountExcelCellStringVal(row.getCell(1));
                //手机账号
                String mobileAccount = ExcelUtils.getMobileAccountExcelCellStringVal(row.getCell(2));
                //设备号
                String deviceId = ExcelUtils.getMobileAccountExcelCellStringVal(row.getCell(3));
                //手机号
                String mobileNumber = ExcelUtils.getMobileAccountExcelCellStringVal(row.getCell(4));
                //卡槽2手机号
                String mobileNumber2 = row.getCell(5) != null ? ExcelUtils.getMobileAccountExcelCellStringVal(row.getCell(5)) : null;

                // 如果两个卡槽手机号都未填写，则不消费不校验，跳过该行
                if (!StringUtils.hasText(mobileNumber) && !StringUtils.hasText(mobileNumber2)) {
                    continue;
                }

                // 标记是否需要清空（解绑）
                boolean clearMobileNumber = "清空".equals(mobileNumber);
                boolean clearMobileNumber2 = "清空".equals(mobileNumber2);

                // 获取手机账号
                MobileAccount account = new MobileAccount();
                MobileAccount existingAccount = accountMap.get(userName);
                if (existingAccount != null) {
                    // UPDATE操作：复用现有记录
                    account.setId(existingAccount.getId());
                    account.setStaffUserName(existingAccount.getStaffUserName());
                    account.setMobileSupplier(mobileSupplier);
                    account.setMobileAccount(mobileAccount);
                    account.setDeviceId(deviceId);
                    // 只有当Excel中填写了手机号，才更新；否则保留现有绑定
                    if (clearMobileNumber) {
                        // 清空绑定
                        account.setMobileNumber("");
                    } else if (StringUtils.hasText(mobileNumber)) {
                        account.setMobileNumber(mobileNumber);
                    } else {
                        account.setMobileNumber(existingAccount.getMobileNumber());
                    }
                    if (clearMobileNumber2) {
                        // 清空绑定
                        account.setMobileNumber2("");
                    } else if (StringUtils.hasText(mobileNumber2)) {
                        account.setMobileNumber2(mobileNumber2);
                    } else {
                        account.setMobileNumber2(existingAccount.getMobileNumber2());
                    }
                    // 保留现有的currentSimSlot，如果为null则设为1
                    if (existingAccount.getCurrentSimSlot() == null) {
                        account.setCurrentSimSlot(1);
                    } else {
                        account.setCurrentSimSlot(existingAccount.getCurrentSimSlot());
                    }
                } else {
                    // CREATE操作：新建记录
                    account.setStaffUserName(userName);
                    account.setMobileSupplier(mobileSupplier);
                    account.setMobileAccount(mobileAccount);
                    account.setDeviceId(deviceId);
                    // 如果是清空标记，设为空字符串；否则只有填写了才设置
                    account.setMobileNumber(clearMobileNumber || StringUtils.hasText(mobileNumber) ? (clearMobileNumber ? "" : mobileNumber) : "");
                    account.setMobileNumber2(clearMobileNumber2 || StringUtils.hasText(mobileNumber2) ? (clearMobileNumber2 ? "" : mobileNumber2) : "");
                    // 新建时设置currentSimSlot默认值
                    account.setCurrentSimSlot(1);
                }

                account.setCreatedBy(userModel.getUserName());
                account.setUpdatedBy(userModel.getUserName());
                account.setCreatedAt(now);
                account.setUpdatedAt(now);
                account.setIsDeleted(false);
                accountsToSave.add(account);

                MobileAccountLog mobileAccountLog = new MobileAccountLog();
                BeanUtils.copyProperties(account, mobileAccountLog);
                if (existingAccount != null) {
                    mobileAccountLog.setChangeType(OperateType.UPDATE);
                    mobileAccountLog.setCreatedAt(now);
                    mobileAccountLog.setCreatedBy(userModel.getUserId().toString());
                    mobileAccountLog.setUpdatedAt(now);
                    mobileAccountLog.setUpdatedBy(userModel.getUserId().toString());
                } else {
                    mobileAccountLog.setChangeType(OperateType.CREATE);
                }
                mobileAccountLog.setMobileAccountId(null); // 将在批量保存后设置
                mobileAccountLog.setId(null);
                logsToSave.add(mobileAccountLog);
            }
        }

        // 批量保存账户
        if (!accountsToSave.isEmpty()) {
            List<MobileAccount> savedAccounts = mobileAccountRepository.saveAll(accountsToSave);

            // 设置日志的MobileAccountId并批量保存
            for (int i = 0; i < savedAccounts.size(); i++) {
                logsToSave.get(i).setMobileAccountId(savedAccounts.get(i).getId());
            }
            mobileAccountLogRepository.saveAll(logsToSave);
        }

        return ResponseEntity.ok().body(null);
    }


    public ResponseEntity checkMobileAccount(MultipartFile multipartFile) throws IOException {
        Workbook workbook = null;
        String fileName = multipartFile.getOriginalFilename();
        try {
            if (fileName.endsWith(XLS)) {
                workbook = new HSSFWorkbook(multipartFile.getInputStream());
            } else if (fileName.endsWith(XLSX)) {
                workbook = new XSSFWorkbook(multipartFile.getInputStream());
            } else {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "文件不是Excel文件！");
            }
        } catch (Exception e) {
            logger.error("手机账号校验失败", e);
            if (e instanceof CjjClientException) {
                throw e;
            }
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "手机账号校验失败！");
        }
        Sheet sheet = workbook.getSheet("Sheet1");
        int rowNum = sheet.getLastRowNum();
        // 校验数据条数
        Integer maxNum = configs.getWorkPhoneMaxNum() + 1;
        if (rowNum > maxNum) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "一次至多"+ configs.getWorkPhoneMaxNum() +"条记录！");
        }
        if(rowNum < 2){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "非法导入！");
        }

        // 第一步：批量读取Excel数据
        List<String> userNamesToQuery = new ArrayList<>();
        Map<Integer, ExcelRowData> rowDataMap = new HashMap<>();

        for (int i = 2; i < rowNum + 1; i++) {
            Row row = sheet.getRow(i);
            if (Objects.nonNull(row)) {
                //用户名
                String userName = ExcelUtils.getMobileAccountExcelCellStringVal(row.getCell(0));
                //手机供应商
                String mobileSupplier = ExcelUtils.getMobileAccountExcelCellStringVal(row.getCell(1));
                String mobileAccount = ExcelUtils.getMobileAccountExcelCellStringVal(row.getCell(2));
                String deviceId = ExcelUtils.getMobileAccountExcelCellStringVal(row.getCell(3));
                String mobileNumber = ExcelUtils.getMobileAccountExcelCellStringVal(row.getCell(4));
                String mobileNumber2 = row.getCell(5) != null ? ExcelUtils.getMobileAccountExcelCellStringVal(row.getCell(5)) : null;

                // 校验必填列和手机号：0-3为必填且非空，4和5至少需要一个有值（卡槽1或卡槽2）
                if (!StringUtils.hasText(userName) || !StringUtils.hasText(mobileSupplier) ||
                        !StringUtils.hasText(mobileAccount) || !StringUtils.hasText(deviceId)) {
                    continue;
                }
                // 检查至少需要一个卡槽的手机号
                if (!StringUtils.hasText(mobileNumber) && !StringUtils.hasText(mobileNumber2)) {
                    continue;
                }

                ExcelRowData rowData = new ExcelRowData(i + 1, userName, mobileSupplier, mobileAccount, deviceId, mobileNumber, mobileNumber2);
                rowDataMap.put(i + 1, rowData);

                userNamesToQuery.add(userName);
            }
        }

        // 第三步：批量查询员工和手机账户信息
        List<User> users = userRepository.findByUserNameIn(userNamesToQuery);
        Map<String, User> userMap = users.stream()
            .filter(u -> ProfessionalStatus.ONTHEJOB.equals(u.getUserStatus()))
            .collect(Collectors.toMap(User::getUserName, u -> u));

        // 批量查询现有账户，用于排除被导入行更新的账户
        Iterable<MobileAccount> existingImportAccounts = mobileAccountRepository.findAll(mobileAccount1.staffUserName.in(userNamesToQuery).and(mobileAccount1.isDeleted.isFalse()));
        Map<String, MobileAccount> existingAccountsByUsername = new HashMap<>();
        for (MobileAccount acc : existingImportAccounts) {
            existingAccountsByUsername.put(acc.getStaffUserName(), acc);
        }

        // 第四步：逐行校验
        List<String> getMobileSuppliers = getMobileSuppliers();
        List<String> errorMessages = new ArrayList<>();

        for (Map.Entry<Integer, ExcelRowData> entry : rowDataMap.entrySet()) {
            int lineNum = entry.getKey();
            ExcelRowData rowData = entry.getValue();

            // 校验员工是否在职
            if (!userMap.containsKey(rowData.userName)) {
                errorMessages.add("第" + lineNum + "行：数据有误");
                continue;
            }

            // 校验手机账号无空格
            if(rowData.mobileAccount.length() != rowData.mobileAccount.trim().length()){
                errorMessages.add("第" + lineNum + "行：数据有误");
                continue;
            }

            // 校验手机供应商
            if (!getMobileSuppliers.contains(rowData.mobileSupplier)) {
                errorMessages.add("第" + lineNum + "行：数据有误");
                continue;
            }

            // 校验至少需要一个卡槽的手机号
            boolean hasMobileNumber = StringUtils.hasText(rowData.mobileNumber) && !"清空".equals(rowData.mobileNumber);
            boolean hasMobileNumber2 = StringUtils.hasText(rowData.mobileNumber2) && !"清空".equals(rowData.mobileNumber2);
            // 标记是否显式清空
            boolean clearMobileNumber = "清空".equals(rowData.mobileNumber);
            boolean clearMobileNumber2 = "清空".equals(rowData.mobileNumber2);
            if (!hasMobileNumber && !hasMobileNumber2) {
                errorMessages.add("第" + lineNum + "行：数据有误");
                continue;
            }

            // 获取现有账户信息
            MobileAccount existingAccount = existingAccountsByUsername.get(rowData.userName);

            // 计算导入后的最终slot1值
            String finalSlot1 = null;
            if (rowData.mobileNumber != null && "清空".equals(rowData.mobileNumber)) {
                finalSlot1 = "";
            } else if (StringUtils.hasText(rowData.mobileNumber)) {
                finalSlot1 = rowData.mobileNumber;
            } else if (existingAccount != null) {
                finalSlot1 = existingAccount.getMobileNumber();
            }

            // 计算导入后的最终slot2值
            String finalSlot2 = null;
            if (rowData.mobileNumber2 != null && "清空".equals(rowData.mobileNumber2)) {
                finalSlot2 = "";
            } else if (StringUtils.hasText(rowData.mobileNumber2)) {
                finalSlot2 = rowData.mobileNumber2;
            } else if (existingAccount != null) {
                finalSlot2 = existingAccount.getMobileNumber2();
            }

            // 检查最终结果是否至少有一个卡槽的手机号
            boolean finalHasSlot1 = StringUtils.hasText(finalSlot1) && !"".equals(finalSlot1);
            boolean finalHasSlot2 = StringUtils.hasText(finalSlot2) && !"".equals(finalSlot2);
            if (!finalHasSlot1 && !finalHasSlot2) {
                errorMessages.add("第" + lineNum + "行：数据有误");
                continue;
            }

            // 校验卡槽1手机号格式
            if (hasMobileNumber) {
                if (!Pattern.matches(REGEX_MOBILE, rowData.mobileNumber)) {
                    errorMessages.add("第" + lineNum + "行：【卡槽1】手机号格式错误");
                    continue;
                }
            }

            // 校验卡槽2手机号格式
            if (hasMobileNumber2) {
                if (!Pattern.matches(REGEX_MOBILE, rowData.mobileNumber2)) {
                    errorMessages.add("第" + lineNum + "行：【卡槽2】手机号格式错误");
                    continue;
                }
            }

            // 校验卡槽1和卡槽2不能相同
            if (finalHasSlot1 && finalHasSlot2 && finalSlot1.equals(finalSlot2)) {
                errorMessages.add("第" + lineNum + "行：两个卡槽手机号不能相同，请检查！");
                continue;
            }

            // 检查同一用户内的号码冲突
            if (existingAccount != null) {
                // 检查输入的卡槽1是否与现有卡槽2相同，且卡槽2没有被清空
                if (hasMobileNumber && rowData.mobileNumber.equals(existingAccount.getMobileNumber2()) && !clearMobileNumber2) {
                    errorMessages.add("第" + lineNum + "行：两个卡槽手机号不能相同，请检查！");
                    continue;
                }
                // 检查输入的卡槽2是否与现有卡槽1相同，且卡槽1没有被清空
                if (hasMobileNumber2 && rowData.mobileNumber2.equals(existingAccount.getMobileNumber()) && !clearMobileNumber) {
                    errorMessages.add("第" + lineNum + "行：两个卡槽手机号不能相同，请检查！");
                }
            }
        }

        log.info("校验不通过错误信息：{}", errorMessages);
        if(!errorMessages.isEmpty()){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, String.join("；", errorMessages));
        }
        return ResponseEntity.ok().body(null);
    }

    // 内部类用于存储Excel行数据
    private static class ExcelRowData {
        int lineNum;
        String userName;
        String mobileSupplier;
        String mobileAccount;
        String deviceId;
        String mobileNumber;
        String mobileNumber2;

        ExcelRowData(int lineNum, String userName, String mobileSupplier, String mobileAccount,
                     String deviceId, String mobileNumber, String mobileNumber2) {
            this.lineNum = lineNum;
            this.userName = userName;
            this.mobileSupplier = mobileSupplier;
            this.mobileAccount = mobileAccount;
            this.deviceId = deviceId;
            this.mobileNumber = mobileNumber;
            this.mobileNumber2 = mobileNumber2;
        }
    }

    public MobileAccountResponse queryMobileAccountByPhone(String phone, Date createTime) {
        MobileAccount mobileAccount = mobileAccountRepository.findmobileNumberByPhone(phone,createTime);
        MobileAccountResponse mobileAccountResponse = new MobileAccountResponse();
        if (mobileAccount!= null) {
//            MobileAccount mobileAccount = byId.get();
            BeanUtils.copyProperties(mobileAccount, mobileAccountResponse);
            Optional<User> one = userRepository.findOne(user.userName.eq(mobileAccount.getStaffUserName()).and(user.userStatus.eq(ProfessionalStatus.ONTHEJOB)));
            if (one.isPresent()) {
                User user = one.get();
                mobileAccountResponse.setStaffRealName(user.getRealName());
                mobileAccountResponse.setStaffNumber(user.getEmployeeNumber());
            }

        }
        return mobileAccountResponse;

    }

    public MobileAccountResponse queryAccountInfoByAccount(String account, Date createTime) {
        String str = DateUtils.convert2Str(createTime, DateUtils.YMDHMS2);
        // 查询手机账号
        MobileAccountLog mobileAccount = mobileAccountLogRepository.findmobileNumberByAccount(account,str);
        MobileAccountResponse mobileAccountResponse = new MobileAccountResponse();
        if (mobileAccount!= null) {
            // 拷贝属性
            BeanUtils.copyProperties(mobileAccount, mobileAccountResponse);
            mobileAccountResponse.setId(mobileAccount.getMobileAccountId());
            // 查询员工信息
            Optional<User> one = userRepository.findOne(user.userName.eq(mobileAccount.getStaffUserName()).and(user.userStatus.eq(ProfessionalStatus.ONTHEJOB)));
            if (one.isPresent()) {
                User user = one.get();
                mobileAccountResponse.setStaffRealName(user.getRealName());
                mobileAccountResponse.setStaffNumber(user.getEmployeeNumber());
                mobileAccountResponse.setAgentNo(user.getEmployeeNumber());
                mobileAccountResponse.setUserUid(user.getUserUid());
                String staffType ="";
                // 判断部门类型
                if("AI".equals(user.getDepartment().getDeptType().toString())){
                    staffType="AI_ROBOT";
                }else if("OUTER".equals(user.getDepartment().getDeptType().toString())){
                    staffType="OUTSOURCING";
                }else if("TEL".equals(user.getDepartment().getDeptType().toString()) || "UNIVERSAL".equals(user.getDepartment().getDeptType().toString())){
                    staffType="O_SYSTEM";
                }
                mobileAccountResponse.setStaffType(staffType);
            }
        }
        return mobileAccountResponse;

    }

    /**
     * 根据用户名删除工作手机配置
     * 用于经办离职流程 - 支持所有离职场景
     *
     * @param staffUserName 员工用户名
     * @param userModel 操作员信息
     */
    public void deleteMobileAccountsByUserName(String staffUserName, UserModel userModel) {
        if (org.apache.commons.lang3.StringUtils.isBlank(staffUserName)) {
            return;
        }

        // 1. 查询该用户的所有非删除状态的工作手机配置
        Iterable<MobileAccount> mobileAccounts = mobileAccountRepository.findAll(
            mobileAccount1.staffUserName.eq(staffUserName)
                .and(mobileAccount1.isDeleted.isFalse())
        );

        if (IterableUtils.isEmpty(mobileAccounts)) {
            return;
        }

        // 2. 转换为ID数组
        Long[] ids = IterableUtils.toList(mobileAccounts).stream()
            .map(MobileAccount::getId)
            .toArray(Long[]::new);

        // 3. 调用现有的deleteMobileAccounts方法进行批量删除
        log.info("【经办离职】删除工作手机配置开始，员工用户名：{}，配置ID数：{}", staffUserName, ids.length);
        this.deleteMobileAccounts(ids, userModel);
        log.info("【经办离职】删除工作手机配置完成，员工用户名：{}", staffUserName);
    }

}
