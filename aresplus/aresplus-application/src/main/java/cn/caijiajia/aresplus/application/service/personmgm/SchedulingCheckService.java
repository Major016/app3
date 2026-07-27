package cn.caijiajia.aresplus.application.service.personmgm;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.listener.PersonSchedulingRowNumListener;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.repository.user.UserSchedulingRepository;
import cn.caijiajia.aresplus.application.service.auth.UserRoleDataAuthService;
import cn.caijiajia.aresplus.application.service.personmgm.fileCheck.SchedulingCheck;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.domain.bo.PersonManagementTaskConfigBo;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.ExcelErrorMsg;
import cn.caijiajia.aresplus.dto.enums.personmgm.ScheduleExecType;
import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserScheduling;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.excel.EasyExcel;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


@Slf4j
@Service
public class SchedulingCheckService implements ApplicationContextAware {

    private ApplicationContext applicationContext;

    @Resource
    private UserRepository userRepository;

    @Resource
    private UserRoleDataAuthService userRoleDataAuthService;

    @Resource
    private UserSchedulingRepository userSchedulingRepository;

    @Resource
    private OssService ossService;

    @Resource
    private Configs configs;

    @Value("${aresplus.person.excel.file.bucketName}")
    private String bucketName;

    @Value("${aresplus.person.excel.file.folderName}")
    private String folderName;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    /**
     * Excel 文件校验
     * 校验流程:每行都要校验，每行按照字段顺序校验
     *
     * @param file
     * @param userModel
     * @return
     * @throws InterruptedException
     */
    public ResponseEntity<Map<String, Object>> checkSchedulingExcel(MultipartFile file, String code, UserModel userModel, Long configId) {
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("msg", "failure");
        resultMap.put("errorNum", null);
        List<PersonSchedulingExcelModel> personSchedulingExcelModels;
        try {
            personSchedulingExcelModels = parasExcel(file.getInputStream(), code);
        } catch (Exception e) {
            resultMap.put("data", "文件解析失败,请重新上传");
            return ResponseEntity.ok().body(resultMap);
        }
        if (CollectionUtils.isEmpty(personSchedulingExcelModels)) {
            resultMap.put("data", "文件内容为空");
            return ResponseEntity.ok().body(resultMap);
        }

        Set<String> excelFirstUserSet = personSchedulingExcelModels.stream().map(PersonSchedulingExcelModel::getFirstPerson)
                .filter(Objects::nonNull).collect(Collectors.toSet());

        //用户数量限制
        PersonManagementTaskConfigBo personManagementTaskConfigBo = configs.getPersonManagementTaskConfigBo();
        int personLimit = personManagementTaskConfigBo.getPersonLimit();

        Set<String> excelSecondUserSet = personSchedulingExcelModels.stream().map(PersonSchedulingExcelModel::getSecondPerson)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        excelFirstUserSet.addAll(excelSecondUserSet);

        if (excelFirstUserSet.size() > personLimit) {
            resultMap.put("data", "上传文件中，主办人员数量超限，最多"+personLimit+"名人员！");
            return ResponseEntity.ok().body(resultMap);
        }
        List<PlcUser> plcUsers = userRepository.checkIfUserLegal(excelFirstUserSet);
        //文件所有用户映射
        Map<String, PlcUser> userMap = plcUsers.stream().collect(Collectors.toMap(PlcUser::getUserName, Function.identity()));
        //当前操作人数据权限
        List<Long> limitUserIdByDataAuth = userRoleDataAuthService.getLimitUserIdByDataAuth(userModel);

        //获取校验处理类
        String check = ScheduleExecType.findCheck(code);
        SchedulingCheck schedulingCheck;
        if (StringUtils.isEmpty(check)) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_EXCEL_TYPE_ERROR_CODE, ErrorResponseConstant.PERSON_EXCEL_TYPE_ERROR_MSG);

        }
        schedulingCheck = (SchedulingCheck) applicationContext.getBean(check);
        List<String> errorMsg = schedulingCheck.checkModel(personSchedulingExcelModels,userMap,limitUserIdByDataAuth, configId);
        if(!CollectionUtils.isEmpty(errorMsg)){
            resultMap.put("data", String.join("\n", errorMsg));
            return ResponseEntity.ok().body(resultMap);
        }
        log.info("文件校验已完成");
        Map<String, Object> stringObjectHashMap = uploadOssFile(file);
        log.info("排班导入已完成");
        resultMap.put("msg", "succeed");
        resultMap.put("userSet", excelFirstUserSet);
        resultMap.putAll(stringObjectHashMap);
        return ResponseEntity.ok().body(resultMap);
    }


    /**
     * 校验用户是否合法
     *
     * @param users
     * @param errorText
     */
    public void checkIfUserLegal(Set<String> users, StringBuilder errorText) {
        List<PlcUser> plcUsers = userRepository.checkIfUserLegal(users);
        if (plcUsers.size() != users.size()) {
            errorText.append(ExcelErrorMsg.USER_NAME_NOT_EXIST_ERROR);

            users.removeAll(plcUsers.stream().map(PlcUser::getUserName)
                    .collect(Collectors.toSet()));

            errorText.append("具体用户为:").append(users);
            errorText.append("\n");
        }
    }

    /**
     * 解析班表调整Excel 中的数据，给发起调用使用，6种
     *
     * @param inputStream
     * @param code
     * @return
     */
    public List<PersonSchedulingExcelModel> parasExcel(InputStream inputStream, String code) {
        List<PersonSchedulingExcelModel> personSchedulingExcelModels = new ArrayList<>();
        try {
            personSchedulingExcelModels = EasyExcel.read(inputStream)
                    .sheet()
                    .head(PersonSchedulingExcelModel.class)
                    .registerReadListener(new PersonSchedulingRowNumListener())
                    .headRowNumber(2)
                    .doReadSync();
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_EXCEL_OTHER_ERROR_CODE,
                    ErrorResponseConstant.PERSON_MGM_TASK_EXCEL_OTHER_ERROR_MSG);
        }
        return personSchedulingExcelModels;
    }

    /**
     * 给发起调用来解析 Excel 信息用的方法
     *
     * @param bucketName
     * @param folder
     * @param fileName
     * @param itemCode
     * @return
     * @throws Exception
     */
    public List<PersonSchedulingExcelModel> getScheduleExcelModel(String bucketName, String folder, String fileName, String itemCode) {
        try (InputStream inputStream = ossService.downloadFile(bucketName, folder, fileName)) {
            List<PersonSchedulingExcelModel> personSchedulingExcelModels = parasExcel(inputStream, itemCode);
            return personSchedulingExcelModels;
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_OSS_DOWNLOAD_ERROR_CODE,
                    ErrorResponseConstant.PERSON_MGM_TASK_OSS_DOWNLOAD_ERROR_MSG, e);
        }
    }

    /**
     * 上传文件到oss桶中
     *
     * @param multipartFile
     * @return
     */
    public HashMap<String, Object> uploadOssFile(MultipartFile multipartFile) {
        try (InputStream inputStream = multipartFile.getInputStream()) {
            String fileName = DateUtils.convert2Str(new Date(), DateUtils.YMD);
            String toString = UUID.randomUUID().toString();
            fileName = fileName + toString + ".xlsx";
            String keyName = folderName + "/" + fileName;
            String contentType = multipartFile.getContentType();

            ossService.uploadFile(bucketName, keyName, inputStream, contentType);

            /**
             * 上传成功后生产路径地址
             */
            Instant instant = Instant.now();
            instant = instant.plusSeconds(300);
            Date date = new Date(instant.toEpochMilli());
            String generateUrl = ossService.generateUrl(bucketName, keyName, date);

            generateUrl = generateUrl.replace("-internal", "");

            HashMap<String, Object> stringHashMap = new HashMap<>();
            stringHashMap.put("msg", "succeed");
            stringHashMap.put("bucketName", bucketName);
            stringHashMap.put("fileName", fileName);
            stringHashMap.put("folder", folderName);
            stringHashMap.put("fileType", contentType);
            stringHashMap.put("size", multipartFile.getSize());
            stringHashMap.put("fileUrl", generateUrl);

            return stringHashMap;
        } catch (Exception e) {
            log.warn(ErrorResponseConstant.PERSON_EXCEL_UPLOAD_ERROR_MSG);

            HashMap<String, Object> stringHashMap = new HashMap<>();
            stringHashMap.put("data", ErrorResponseConstant.PERSON_EXCEL_UPLOAD_ERROR_MSG);
            stringHashMap.put("msg", "failure");

            return stringHashMap;
        }
    }

    public String downloadUserTemplateFile() {
        Map<String, String> excelFileMap = configs.getExcelUserFileMap();
        return queryFileUrl(excelFileMap);
    }

    public String downloadPersonTemplateFile() {
        Map<String, String> excelFileMap = configs.getExcelPersonFileMap();
        return queryFileUrl(excelFileMap);
    }

    /**
     * 查询文件的 Url 地址
     *
     * @param excelFileMap
     * @return
     */
    private String queryFileUrl(Map<String, String> excelFileMap) {
        String bucket = excelFileMap.get("bucket");
        String folder = excelFileMap.get("folder");
        String fileName = excelFileMap.get("fileName");

        String keyName = folder + "/" + fileName;

        /**
         * 上传成功后生产路径地址
         */
        Instant instant = Instant.now().plusSeconds(300);
        Date date = new Date(instant.toEpochMilli());
        String generateUrl = ossService.generateUrl(bucket, keyName, date);
        generateUrl = generateUrl.replace("-internal", "");

        return generateUrl;
    }

    /**
     * 获取半天的日期集合
     */
    public Set<Date> getHalfDaySet(Date startDate, Integer startDateType, Date endDate, Integer endDateType) {
        Set<Date> halfDaySet = new HashSet<>();
        if (startDateType.equals(1)) {
            halfDaySet.add(startDate);
        }
        if (startDateType.equals(endDateType) && startDate.equals(endDate)) {
            halfDaySet.add(startDate);
        }
        if (endDateType.equals(0)) {
            halfDaySet.add(endDate);
        }
        return halfDaySet;
    }

    public int getScheduleYCount(PlcUserScheduling plcUserScheduling) {
        int yCount = 0;
        yCount += plcUserScheduling.haveScheduling() ? 1 : 0;
        yCount += plcUserScheduling.haveSchedulingRest() ? 1 : 0;
        yCount += plcUserScheduling.haveAnnualLeave() ? 1 : 0;
        yCount += plcUserScheduling.haveCompassionateLeave() ? 1 : 0;
        yCount += plcUserScheduling.haveSickLeave() ? 1 : 0;
        yCount += plcUserScheduling.haveSchedulingOther() ? 1 : 0;
        return yCount;
    }

}
