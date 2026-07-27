package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.QUser;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.entity.managentment.UserScheduling;
import cn.fintecher.fplms.service.listener.UserSchedulingListener;
import cn.fintecher.fplms.service.model.UserSchedulingExcelModel;
import cn.fintecher.fplms.service.model.request.SaveSchedulingRequest;
import cn.fintecher.fplms.service.model.request.SchedulingRequest;
import cn.fintecher.fplms.service.model.response.UserSchedulingEntity;
import cn.fintecher.fplms.service.model.response.UserSchedulingExportModel;
import cn.fintecher.fplms.service.model.response.UserSchedulingResponse;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.repository.UserSchedulingRepository;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.TimeInterval;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.exception.ExcelAnalysisException;
import com.alibaba.excel.exception.ExcelCommonException;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.transaction.Transactional;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;

/**
 * The type User scheduling service.
 */
@Service("userSchedulingService")
public class UserSchedulingService {
    private static Logger logger = LoggerFactory.getLogger(UserSchedulingService.class);
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserSchedulingRepository userSchedulingRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private UserSchedulingListener userSchedulingListener;
    @Autowired
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private UserRoleDataAuthService userRoleDataAuthService;
    @Resource
    private DistributedLock distributedLock;

    /**
     * Find scheduling response entity.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the response entity
     */
    public ResponseEntity<Page<UserSchedulingResponse>> findScheduling(SchedulingRequest request, UserModel userModel) {
        if (StringUtils.isBlank(request.getCurrentMonth())) {
            return ResponseEntity.ok().body(null);
        }
        List<UserSchedulingResponse> responses = new ArrayList<>();
        String[] split = request.getCurrentMonth().split("-");
        request.setUserName(StringUtils.isEmpty(request.getUserName()) ? request.getUserName() : "%" + request.getUserName() + "%");
        request.setRealName(StringUtils.isEmpty(request.getRealName()) ? request.getRealName() : "%" + request.getRealName() + "%");
        // 如果机构不为空，追加机构下的子机构
        List<Long> deptIds = request.getDeptId();
        if (Objects.nonNull(deptIds) && deptIds.size() > 0) {
            List<Long> deptAllIds = new ArrayList<>();
            for (Long dId: deptIds) {
                deptAllIds.addAll(departmentService.getParentIdBySubDepartmentsId(dId, Boolean.FALSE));
            }
            Optional.ofNullable(userRoleDataAuthService.getLimitDeptIdByDataAuth(userModel)).ifPresent(deptAllIds::retainAll);
            request.getDeptId().addAll(deptAllIds);
        }
        BooleanBuilder booleanBuilder = request.generateQueryBuilder();
        Optional.ofNullable(userRoleDataAuthService.getLimitUserIdByDataAuth(userModel)).ifPresent(userIdList -> booleanBuilder.and(QUser.user.id.in(userIdList)));
        Sort sort = new Sort(Sort.Direction.DESC, "updatedAt");
        Integer page = request.getPage();
        Integer size = request.getSize();
        if ("null".equals(String.valueOf(page)) || "null".equals(String.valueOf(size))) {
            long count = userRepository.count(booleanBuilder);
            page = 0;
            size = Integer.valueOf((int) (count == 0 ? 10 : count));
        }
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<User> all = userRepository.findAll(booleanBuilder, pageable);
        all.forEach(user -> {
            UserSchedulingResponse userSchedulingResponse = modelMapper.map(user, UserSchedulingResponse.class);
            userSchedulingResponse.setAgentId(user.getId());
            userSchedulingResponse.setDeptName(user.getDepartment().getDeptName());
            List<UserScheduling> byUserId = userSchedulingRepository.findByUserId(user.getId(), split[0], split[1]);
            HashSet<UserSchedulingEntity> userSchedulings = new HashSet<>();
            if (!CollectionUtils.isEmpty(byUserId)) {
                Double i = 0d;
                Double b = 0d;
                for (int j = 0; j < byUserId.size(); j++) {
                    UserSchedulingEntity userSchedulingEntity = new UserSchedulingEntity();
                    BeanUtils.copyProperties(byUserId.get(j), userSchedulingEntity);
                    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-M-d");
                    try {
                        String dateString = formatter.format(byUserId.get(j).getSchedulingDate());
                        userSchedulingEntity.setSchedulingDate(dateString);

                    } catch (Exception e) {
                        logger.error("日期转换错误{}", e.getMessage());
                    }
                    boolean schedul = false;
                    boolean rest = false;
                    if ("Y".equals(byUserId.get(j).getScheduling())) {
                        schedul = true;
                    }
                    if ("Y".equals(byUserId.get(j).getSchedulingRest()) || "Y".equals(byUserId.get(j).getAnnualLeave())
                            || "Y".equals(byUserId.get(j).getCompassionateLeave()) || "Y".equals(byUserId.get(j).getSickLeave())
                            || "Y".equals(byUserId.get(j).getSchedulingOther())) {
                        rest = true;
                    }
                    if (schedul && rest) {
                        i = i + 0.5;
                        b = b + 0.5;
                    } else {
                        if (schedul && !rest) {
                            i += 1;
                        }
                        if (!schedul && rest) {
                            b += 1;
                        }
                    }

                    if (null == userSchedulingEntity.getScheduling()) {
                        userSchedulingEntity.setScheduling("");
                    }
                    if (null == userSchedulingEntity.getPartScheduling()) {
                        userSchedulingEntity.setPartScheduling("");
                    }
                    if (null == userSchedulingEntity.getSchedulingDate()) {
                        userSchedulingEntity.setSchedulingDate("");
                    }
                    if (null == userSchedulingEntity.getSchedulingRest()) {
                        userSchedulingEntity.setSchedulingRest("");
                    }
                    if (null == userSchedulingEntity.getSchedulingOther()) {
                        userSchedulingEntity.setSchedulingOther("");
                    }
                    if (null == userSchedulingEntity.getAnnualLeave()) {
                        userSchedulingEntity.setAnnualLeave("");
                    }
                    if (null == userSchedulingEntity.getCompassionateLeave()) {
                        userSchedulingEntity.setCompassionateLeave("");
                    }
                    if (null == userSchedulingEntity.getSickLeave()) {
                        userSchedulingEntity.setSickLeave("");
                    }
                    if (null == userSchedulingEntity.getRemake()) {
                        userSchedulingEntity.setRemake("");
                    }
                    userSchedulings.add(userSchedulingEntity);
                }
                userSchedulingResponse.setSchedulingDays(String.valueOf(i));
                userSchedulingResponse.setRestDays(String.valueOf(b));

            }
            userSchedulingResponse.setUserSchedulingSet(userSchedulings);
            responses.add(userSchedulingResponse);
        });
        Page<UserSchedulingResponse> userResponsePage = new PageImpl<>(responses, all.getPageable(), all.getTotalElements());
        return ResponseEntity.ok().body(userResponsePage);
    }

    /**
     * Save scheduling response entity.
     *
     * @param request the request
     * @return the response entity
     */
    public ResponseEntity<Void> saveScheduling(SaveSchedulingRequest request) {
        for (int i = 0; i < request.getUserId().size(); i++) {
            Date beginDate = null;
            Date endDate = null;
            try {
                beginDate = new SimpleDateFormat("yyyy-M-d").parse(request.getSchedulingBeginDate());
                endDate = new SimpleDateFormat("yyyy-M-d").parse(request.getSchedulingEndDate());
            } catch (Exception e) {
                logger.error("日期转换错误{}", e.getMessage());
            }
            if (beginDate == null || beginDate.compareTo(addOneDay(new Date(), -1)) < 1) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "排班开始日期不能为空且大于等于当前日期");
            }
            if (endDate == null || endDate.compareTo(beginDate) < 0) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "排班结束日期不能为空且大于等于排班开始日期日期");
            }
            ArrayList<Long> delId = new ArrayList<>();
            ArrayList<UserScheduling> userSchedulings = new ArrayList<>();
            while (endDate.compareTo(beginDate) >= 0) {
                if (StringUtils.isBlank(request.getPartScheduling()) &&
                        StringUtils.isBlank(request.getScheduling()) &&
                        StringUtils.isBlank(request.getSchedulingOther()) &&
                        StringUtils.isBlank(request.getAnnualLeave()) &&
                        StringUtils.isBlank(request.getCompassionateLeave()) &&
                        StringUtils.isBlank(request.getSickLeave()) &&
                        StringUtils.isBlank(request.getSchedulingRest())) {
                    delId.add(userSchedulingRepository.findBySchedulingDateAndUserId(beginDate, request.getUserId().get(i)));
                    beginDate = addOneDay(beginDate, 1);
                } else {
                    Long id = userSchedulingRepository.findBySchedulingDateAndUserId(beginDate, request.getUserId().get(i));
                    UserScheduling userScheduling = new UserScheduling();
                    BeanUtils.copyProperties(request, userScheduling);
                    userScheduling.setId(id);
                    userScheduling.setUserId(request.getUserId().get(i));
                    userScheduling.setSchedulingDate(beginDate);
                    userScheduling.setCreatedAt(new Date());
                    userScheduling.setUpdatedAt(new Date());
                    userSchedulings.add(userScheduling);
                    beginDate = addOneDay(beginDate, 1);
                }
            }
            userSchedulingRepository.saveAll(userSchedulings);
            if (!CollectionUtils.isEmpty(delId)) {
                userSchedulingRepository.deleteAllById(delId);
            }
        }
        return ResponseEntity.ok().body(null);
    }

    /**
     * Add one day date.
     *
     * @param date the date
     * @param i    the
     * @return the date
     */
    public Date addOneDay(Date date, int i) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(Calendar.DAY_OF_MONTH, i);
        return c.getTime();
    }

    /**
     * 排班excel导入解析
     *
     * @param file      文件
     * @param userModel 登录用户
     * @return ResponseEntity<Map < String, Object>>
     * @throws InterruptedException e
     */
    public ResponseEntity<Map<String, Object>> tryUserSchedulingExcel(MultipartFile file, UserModel userModel) throws InterruptedException {
        // 加锁
        String key = DistributedLockConstant.USER_SCHEDULING_EXCEL_UPLOAD_LOCK + userModel.getUserId();
        boolean isLock = distributedLock.tryLockV1(key, -1, -1);
        if (!isLock) {
            // 锁失败
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.BUSY_OPERATION_MSG);
        }
        try {
            return this.userSchedulingExcel(file, userModel);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 排班excel导入解析
     *
     * @param file      the file
     * @param userModel the user model
     * @return response entity
     * @throws InterruptedException the interrupted exception
     */
    public ResponseEntity<Map<String, Object>> userSchedulingExcel(MultipartFile file, UserModel userModel) throws InterruptedException {
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("msg", "failure");
        resultMap.put("errorNum", null);

        try {
            UserSchedulingListener.userExcelModel.clear();
            EasyExcel.read(file.getInputStream(), UserSchedulingExcelModel.class, userSchedulingListener).sheet().doRead();
        } catch (Exception e) {
            if (e instanceof ExcelCommonException) {
                resultMap.put("data", "文件解析失败,请重新上传");
                return ResponseEntity.ok().body(resultMap);
            }
            if (e instanceof ExcelAnalysisException) {
                resultMap.put("data", "文件数据转换有误,请确保数据正确性");
                return ResponseEntity.ok().body(resultMap);
            }
            resultMap.put("data", "系统异常");
            return ResponseEntity.ok().body(resultMap);
        }
        StringBuilder errorText = UserSchedulingListener.errorText;
        List<UserSchedulingExcelModel> userExcelModel = UserSchedulingListener.userExcelModel;
        if (StringUtils.isNotBlank(errorText)) {
            String errorMsg = errorText.substring(0, errorText.lastIndexOf(","));
            if (errorMsg.length() > 100) {
                errorMsg = errorMsg.substring(0, 100);
            }

            resultMap.put("data", errorMsg);
            errorText.delete(0, errorText.length());
            userExcelModel.clear();
            return ResponseEntity.ok().body(resultMap);
        }
        if (userExcelModel.isEmpty()) {
            resultMap.put("data", "文件内容为空");
            return ResponseEntity.ok().body(resultMap);
        }
        Map<String, List<Integer>> userMap = new HashMap<>();
        Map<String, List<UserSchedulingExcelModel>> userExcelModelMap = new HashMap<>();
        Set<String> userNameSet = new HashSet<>();
        List<String> userNameList =
                Optional.ofNullable(userRoleDataAuthService.getLimitUserIdByDataAuth(userModel))
                        .map(userIdList -> userRepository.queryUserNameByUserId(userIdList))
                        .orElseGet(Collections::emptyList);
        userExcelModel.forEach(model -> {
            String userName = model.getUserName();
            if (!CollectionUtils.isEmpty(userNameList) && !userNameList.contains(userName)) {
                throw new CjjClientException(ErrorResponseConstant.DATA_AUTH_ERROR_CODE,
                        ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
            }
            userNameSet.add(userName);

            if (null == userMap.get(userName)) {
                List<Integer> idIndexList = new ArrayList<>();
                idIndexList.add(model.getRowNum());
                userMap.put(userName, idIndexList);
            } else {
                List<Integer> idIndexList = userMap.get(userName);
                idIndexList.add(model.getRowNum());
            }

            if (null == userExcelModelMap.get(userName)) {
                List<UserSchedulingExcelModel> userSchedulingExcelModelList = new ArrayList<>();
                userSchedulingExcelModelList.add(model);
                userExcelModelMap.put(userName, userSchedulingExcelModelList);
            } else {
                List<UserSchedulingExcelModel> userSchedulingExcelModelList = userExcelModelMap.get(userName);
                userSchedulingExcelModelList.add(model);
            }
        });

        Map<Integer, String> errorMsgMap = new HashMap<>();
        StringBuffer errorBuilder = new StringBuffer();
        userNameSet.forEach(nameSet -> {
            String result = checkUser(nameSet);

            if ("A".equals(result)) {
                List<Integer> idIndexList = userMap.get(nameSet);

                idIndexList.forEach(rowNum -> {
                    String builder = "第" + rowNum + "行的【用户名】不存在:" + nameSet + ",";
                    errorMsgMap.put(rowNum, builder);
                });
            }

            if ("B".equals(result)) {
                List<Integer> idIndexList = userMap.get(nameSet);

                idIndexList.forEach(rowNum -> {
                    String builder = "第" + rowNum + "行的【用户名】该用户处于停职状态:" + nameSet + ",";
                    errorMsgMap.put(rowNum, builder);
                });
            }
        });

        Stream<Integer> sorted = errorMsgMap.keySet().stream().sorted();
        sorted.forEach(key -> errorBuilder.append(errorMsgMap.get(key)));

        if (StringUtils.isNotBlank(errorBuilder) && errorBuilder.indexOf(",") > -1) {
            String errorMsg = errorBuilder.substring(0, errorBuilder.lastIndexOf(","));
            if (errorMsg.length() > 100) {
                errorMsg = errorMsg.substring(0, 100);
            }

            resultMap.put("data", errorMsg);
            errorBuilder.delete(0, errorBuilder.length());
            userExcelModel.clear();
            return ResponseEntity.ok().body(resultMap);
        }


        List<UserScheduling> userSchedulingList = new ArrayList<>();
        processUserSchedulingList(userExcelModelMap, userSchedulingList);

        logger.info("排班导入已完成,时间:{}", LocalDateUtils.getDateStr());
        userExcelModel.clear();
        resultMap.put("msg", "succeed");
        return ResponseEntity.ok().body(resultMap);
    }

    /**
     * @param userName
     * @return A:用户名不存在，B用户离职，C用户在职
     */
    private String checkUser(String userName) {
        String key = "UserSchedulingExcel" + ":" + userName;
        Boolean hasKey = jacksonObjectRedisTemplate.hasKey(key);

        if (Boolean.TRUE.equals(hasKey)) {
            return (String) jacksonObjectRedisTemplate.opsForValue().get(key);
        } else {
            // 1分钟后过期
            long expiredTime = 1;

            List<User> byUserName = userRepository.findByUserName(userName);
            if (byUserName.isEmpty()) {
                jacksonObjectRedisTemplate.opsForValue().set(key, "A", expiredTime, TimeUnit.MINUTES);
                return "A";
            }

            boolean flag = false;
            for (User user : byUserName) {
                if (ProfessionalStatus.DIMISSION.toString().equals(user.getUserStatus().toString())) {
                    flag = true;
                    break;
                }
            }
            if (flag) {
                jacksonObjectRedisTemplate.opsForValue().set(key, "B", expiredTime, TimeUnit.MINUTES);
                return "B";
            } else {
                jacksonObjectRedisTemplate.opsForValue().set(key, "C", expiredTime, TimeUnit.MINUTES);
            }
        }

        return "C";
    }

    private void processUserSchedulingList(Map<String, List<UserSchedulingExcelModel>> userExcelModelMap, List<UserScheduling> userSchedulingList) throws InterruptedException {
        // 线程数使用排版的用户人数
        int threadNum = userExcelModelMap.keySet().size();
        ExecutorService executorService = Executors.newFixedThreadPool(threadNum);

        List<Callable<List<UserScheduling>>> taskList = new ArrayList<>();
        userExcelModelMap.forEach((userName, excelModelList) -> {
            Callable<List<UserScheduling>> task = () -> processUserSchedulingList(userName, excelModelList);
            taskList.add(task);
        });

        List<Future<List<UserScheduling>>> futures = executorService.invokeAll(taskList);

        futures.forEach(f -> {
            try {
                userSchedulingList.addAll(f.get());
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
            }
        });

        executorService.shutdown();
    }

    /**
     * Process user scheduling list list.
     *
     * @param userName       the user name
     * @param excelModelList the excel model list
     * @return the list
     */
    @Transactional
    public List<UserScheduling> processUserSchedulingList(String userName, List<UserSchedulingExcelModel> excelModelList) {
        List<UserScheduling> userSchedulingList = new ArrayList<>();

        String redisKey = "userRepository" + ":" + userName;
        Boolean hasKey = jacksonObjectRedisTemplate.hasKey(redisKey);
        Long userId;
        if (Boolean.TRUE.equals(hasKey)) {
            Object value = jacksonObjectRedisTemplate.opsForValue().get(redisKey);
            if (null != value) {
                userId = Long.parseLong(value.toString());
            } else {
                userId = userRepository.findUserIdByUserName(userName);
                jacksonObjectRedisTemplate.opsForValue().set(redisKey, userId, 1, TimeUnit.MINUTES);
            }
        } else {
            userId = userRepository.findUserIdByUserName(userName);
            jacksonObjectRedisTemplate.opsForValue().set(redisKey, userId, 1, TimeUnit.MINUTES);
        }

        TimeInterval timer = DateUtil.timer();
        for (UserSchedulingExcelModel excelModel : excelModelList) {
            UserScheduling userScheduling = new UserScheduling();
            BeanUtils.copyProperties(excelModel, userScheduling);

            userScheduling.setUserId(userId);
            Date date = null;
            try {
                date = DateUtils.parseDate(excelModel.getSchedulingDate(), "yyyy-MM-dd");
            } catch (ParseException e) {
                e.printStackTrace();
            }
            Long id = userSchedulingRepository.findBySchedulingDateAndUserId(date, userId);
            if (null != id) {
                userScheduling.setId(id);
            }
            userScheduling.setSchedulingDate(date);
            userScheduling.setCreatedAt(new Date());
            userScheduling.setUpdatedAt(new Date());
            userSchedulingList.add(userScheduling);
        }
        logger.info("耗时:{}", timer.intervalSecond());

        userSchedulingRepository.saveAll(userSchedulingList);
        return userSchedulingList;
    }

    /**
     * 数据 所选机构及子机构的所有用户
     *
     * @param request   the request
     * @param userModel the user model
     * @return scheduling datas
     */
    public List<UserSchedulingExportModel> getSchedulingDatas(SchedulingRequest request, UserModel userModel) {
        String[] split = request.getCurrentMonth().split("-");
        request.setUserName(StringUtils.isEmpty(request.getUserName()) ? request.getUserName() : "%" + request.getUserName() + "%");
        request.setRealName(StringUtils.isEmpty(request.getRealName()) ? request.getRealName() : "%" + request.getRealName() + "%");

        // 如果机构不为空，追加机构下的子机构
        List<Long> deptIds = request.getDeptId();
        if (Objects.nonNull(deptIds) && deptIds.size() > 0) {
            List<Long> deptAllIds = new ArrayList<>();
            for (Long dId: deptIds) {
                deptAllIds.addAll(departmentService.getParentIdBySubDepartmentsId(dId, Boolean.FALSE));
            }
            Optional.ofNullable(userRoleDataAuthService.getLimitDeptIdByDataAuth(userModel)).ifPresent(deptAllIds::retainAll);
            request.getDeptId().addAll(deptAllIds);
        }
        BooleanBuilder booleanBuilder = request.generateQueryBuilder();
        Optional.ofNullable(userRoleDataAuthService.getLimitUserIdByDataAuth(userModel)).ifPresent(userIdList -> booleanBuilder.and(QUser.user.id.in(userIdList)));
        Iterable<User> all = userRepository.findAll(booleanBuilder);
        List<UserSchedulingExportModel> responsesExport = new ArrayList<>();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        all.forEach(user -> {
            List<UserScheduling> byUserId = userSchedulingRepository.findByUserId(user.getId(), split[0], split[1]);
            byUserId.forEach(userScheduling -> {
                UserSchedulingExportModel model = new UserSchedulingExportModel();
                BeanUtils.copyProperties(userScheduling, model);
                model.setSchedulingDate(simpleDateFormat.format(userScheduling.getSchedulingDate()));
                model.setUserName(user.getUserName());
                responsesExport.add(model);
            });
        });
        if (responsesExport.isEmpty()) {
            return new ArrayList<>();
        }
        return responsesExport;
    }

    /**
     * 可以替换为OSS方案：上传到OSS并导出集群架构优化引起调用不同节点
     * <p>
     * response.setContentLength((int) new File(fileDir + "/" + fileName + ".xlsx").length());
     *
     * @param schedRequest the sched request
     * @param response     the response
     * @param userModel    the user model
     */
    public void exportScheduLingDown(SchedulingRequest schedRequest, HttpServletResponse response,
                                     UserModel userModel) {
        List<UserSchedulingExportModel> dataLists = this.getSchedulingDatas(schedRequest, userModel);
        String fileName = "排班_" + UUID.randomUUID() + DateUtil.format(new Date(), "yyMMddHHmmss");
        try {
            response.reset();
            response.setCharacterEncoding(StandardCharsets.UTF_8.toString());
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.addHeader("Pargam", "no-cache");
            response.addHeader("Cache-Control", "no-cache");
            response.addHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8.toString()) + ".xlsx");
            response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
            EasyExcel.write(response.getOutputStream(), UserSchedulingExportModel.class).excelType(ExcelTypeEnum.XLSX).sheet("排班信息").doWrite(dataLists);
        } catch (IOException e) {
            e.printStackTrace();
            logger.error("排班数据导出有误：{}", e.getMessage());
        }
    }

}
