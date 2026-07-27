package cn.caijiajia.collectionmeasure.application.service.perform;

import cn.caijiajia.collectionmeasure.domain.enums.PerformFieldKey;
import cn.caijiajia.collectionmeasure.dto.req.MeasureSelectUserReq;
import cn.caijiajia.collectionmeasure.dto.resp.PageResponse;
import cn.caijiajia.collectionmeasure.dto.resp.QueryUserInfoResp;
import cn.caijiajia.collectionmeasure.infrastructure.dao.PerformBaseIndicatorDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformBaseIndicator;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.cursor.Cursor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.util.*;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/7/26 11:00
 */
@Slf4j
@Service
public class IndicatorService {

    @Resource
    private PerformBaseIndicatorDAO performBaseIndicatorDAO;
    /**
     * 用户基本信息key-简单
     */
    public static final List<String> SIMPLE_BASE_INFO_KEYS = Arrays.asList(
            PerformFieldKey.USER_NAME.getCode(),
            PerformFieldKey.REAL_NAME.getCode(),
            PerformFieldKey.JOB_MARKET.getCode(),
            PerformFieldKey.DIRECTOR.getCode(),
            PerformFieldKey.SUPERVISOR.getCode(),
            PerformFieldKey.JOB_LABEL.getCode(),
            PerformFieldKey.USER_TYPE.getCode());
    /**
     * 用户基本信息key-全
     */
    public static final List<String> FULL_BASE_INFO_KEYS = Arrays.asList(
            PerformFieldKey.REAL_NAME.getCode(),
            PerformFieldKey.USER_NAME.getCode(),
            PerformFieldKey.JOB_LABEL.getCode(),
            PerformFieldKey.JOB_MARKET.getCode(),
            PerformFieldKey.DIRECTOR.getCode(),
            PerformFieldKey.SUPERVISOR.getCode(),
            PerformFieldKey.HEAD_OF_THE_CITY.getCode());

    /**
     * 用户名集合转换为员工号集合
     *
     * @param req req
     * @return List<String>
     */
    public PageResponse<String> getPageEmployeeNoBySearchParam(MeasureSelectUserReq req) {
        // 获取用户名的员工号集合
        List<String> employeeNoBySearchParamList = this.getEmployeeNoBySearchParam(req);
        if (CollectionUtils.isEmpty(employeeNoBySearchParamList)) {
            return PageResponse.empty();
        }
        // sort
        Collections.sort(employeeNoBySearchParamList);
        // page
        List<List<String>> list = Lists.partition(employeeNoBySearchParamList, req.getPageSize());
        Long total = (long) employeeNoBySearchParamList.size();
        int pages = list.size();
        // pageNum from 1
        List<String> item = req.getPageNum() > pages ? Collections.emptyList() : list.get(req.getPageNum() - 1);
        return PageResponse.of(total, pages, item);
    }

    /**
     * 获取用户名的员工号集合
     *
     * @param req req
     * @return List<String>
     */
    private List<String> getEmployeeNoBySearchParam(MeasureSelectUserReq req) {
        String tenantCode = req.getTenantCode();
        // 队列+用户账号
        List<String> employeeNoBaseList = performBaseIndicatorDAO.selectByAttendanceDateAndUserNames(req.getMeasureDate(),
                req.getQueueNames(), PerformFieldKey.USER_NAME.getCode(), req.getUserNames(), tenantCode);
        if (CollectionUtils.isEmpty(employeeNoBaseList)) {
            return Collections.emptyList();
        }
        // 作业标签
        List<String> jobLabels = req.getJobLabels();
        if (!CollectionUtils.isEmpty(jobLabels)) {
            List<String> employeeNoByJobLabelList = performBaseIndicatorDAO.selectByAttendanceDateAndJobLabels(req.getMeasureDate(),
                    req.getQueueNames(), PerformFieldKey.JOB_LABEL.getCode(), jobLabels, tenantCode);
            if (CollectionUtils.isEmpty(employeeNoByJobLabelList)) {
                return Collections.emptyList();
            }
            // 交集
            employeeNoBaseList.retainAll(employeeNoByJobLabelList);
            if (CollectionUtils.isEmpty(employeeNoBaseList)) {
                return Collections.emptyList();
            }
        }
        // 职场
        List<String> jobMarkets = req.getJobMarkets();
        if (!CollectionUtils.isEmpty(jobMarkets)) {
            List<String> employeeNoByJobMarketList = performBaseIndicatorDAO.selectByAttendanceDateAndJobMarkets(req.getMeasureDate(),
                    req.getQueueNames(), PerformFieldKey.JOB_MARKET.getCode(), jobMarkets, tenantCode);
            if (CollectionUtils.isEmpty(employeeNoByJobMarketList)) {
                return Collections.emptyList();
            }
            // 交集
            employeeNoBaseList.retainAll(employeeNoByJobMarketList);
            if (CollectionUtils.isEmpty(employeeNoBaseList)) {
                return Collections.emptyList();
            }
        }
        return employeeNoBaseList;
    }

    /**
     * 游标的流式查询所有用户的绩效宽表记录信息
     * @param fieldKeys
     * @return
     */
    @Transactional
    public Map<String, QueryUserInfoResp> getAllEmployeeIndicatorList(Date attendanceDate, List<String> employeeNoList, List<String> fieldKeys) {
        Map<String, QueryUserInfoResp> userInfoRespMap = new HashMap<>();
        // 若无直接返回
        if (CollectionUtils.isEmpty(fieldKeys) || attendanceDate == null) {
            return userInfoRespMap;
        }
        // 获取绩效值列表
        try (Cursor<PerformBaseIndicator> indicatorCursor = performBaseIndicatorDAO.selectFlatRecordForCursor(attendanceDate, employeeNoList, fieldKeys)) {
            indicatorCursor.forEach(item -> {
                if (userInfoRespMap.get(item.getEmployeeNumber()) == null) {
                    userInfoRespMap.put(item.getEmployeeNumber(), QueryUserInfoResp.builder()
                            .employeeNo(item.getEmployeeNumber())
                            .employeeNumber(item.getEmployeeNumber())
                            .queueName(item.getQueueName()).build());
                }
                // 反射进行set赋值
                try {
                    Field objField = QueryUserInfoResp.class.getDeclaredField(item.getFieldKey());
                    objField.setAccessible(true);
                    objField.set(userInfoRespMap.get(item.getEmployeeNumber()), item.getFieldValue());
                } catch (Exception e) {
                    log.warn("获取绩效宽表的值列表时，fieldKeys中[{}]不在赋值的实体对象QueryUserInfoResp中，错误：", item.getFieldKey(), e);
                }
            });
        }catch (Exception ex){
            log.error("获取绩效宽表fieldKeys中[{}]的值列表时，流式查询错误：", fieldKeys, ex);
        }
        return userInfoRespMap;
    }

    /**
     * 游标的流式查询所有用户的绩效宽表记录信息
     *
     * @param attendanceDate 出勤日期
     * @param employeeNoList 员工工号
     * @param fieldKeys      fieldKeys
     * @return Map<String, Map<String, String>>
     */
    @Transactional
    public Map<String, Map<String, String>> getAllEmployeeIndicatorMapList(Date attendanceDate, List<String> employeeNoList, List<String> fieldKeys) {
        Map<String, Map<String, String>> userInfoRespMap = new HashMap<>();
        // 若无直接返回
        if (CollectionUtils.isEmpty(fieldKeys) || attendanceDate == null) {
            return userInfoRespMap;
        }
        // 获取绩效值列表
        try (Cursor<PerformBaseIndicator> indicatorCursor = performBaseIndicatorDAO.selectFlatRecordForCursor(attendanceDate, employeeNoList, fieldKeys)) {
            indicatorCursor.forEach(item -> {
                Map<String, String> fieldKeyAndValueMap = userInfoRespMap.get(item.getEmployeeNumber());
                if (fieldKeyAndValueMap == null) {
                    fieldKeyAndValueMap = new HashMap<>();
                }
                fieldKeyAndValueMap.put(item.getFieldKey(), item.getFieldValue());
                userInfoRespMap.put(item.getEmployeeNumber(), fieldKeyAndValueMap);
            });
        }catch (Exception ex){
            log.error("获取绩效宽表fieldKeys中[{}]的值列表时，流式查询错误：", fieldKeys, ex);
        }
        return userInfoRespMap;
    }

}
