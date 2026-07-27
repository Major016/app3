package cn.caijiajia.collectionchannel.application.service.pressingkey;

import cn.caijiajia.collectionchannel.dto.req.pressingkey.PressingKeyByDayReq;
import cn.caijiajia.collectionchannel.dto.req.pressingkey.PressingKeyByMonthReq;
import cn.caijiajia.collectionchannel.dto.req.pressingkey.PressingKeyQueryTypeEnum;
import cn.caijiajia.collectionchannel.dto.resp.pressingkey.*;
import cn.caijiajia.collectionchannel.infrastructure.configuration.Configs;
import cn.caijiajia.collectionchannel.infrastructure.dao.AdsAppCollectPushSessionPressingKeyDaySummaryDfDAO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The type Pressing key service.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /3/30
 */
@Service
@Slf4j
public class PressingKeyService {
    @Resource
    private AdsAppCollectPushSessionPressingKeyDaySummaryDfDAO adsAppCollectPushSessionPressingKeyDaySummaryDfDAO;

    @Resource
    private Configs configs;

    /**
     * Query pressing key month summary pressing key by month resp.
     *
     * @param pressingKeyByMonthReq the pressing key by month req
     * @return the pressing key by month resp
     */
    public PressingKeyByMonthResp queryPressingKeyMonthSummary(PressingKeyByMonthReq pressingKeyByMonthReq){
        String type = pressingKeyByMonthReq.getType();
        String uid = pressingKeyByMonthReq.getUid();
        PressingKeyQueryTypeEnum typeEnum = EnumUtils.getEnum(PressingKeyQueryTypeEnum.class, type);
        if(Objects.isNull(typeEnum) || StringUtils.isBlank(uid)){
            return null;
        }
        //获取有效月份
        List<String> monthList = adsAppCollectPushSessionPressingKeyDaySummaryDfDAO.queryMonth(uid);
        if(CollectionUtils.isEmpty(monthList)){
            return null;
        }
        List<Map<String, Object>> monthSummaryList = adsAppCollectPushSessionPressingKeyDaySummaryDfDAO.queryPressingKeyMonthSummary(uid);
        if(CollectionUtils.isEmpty(monthSummaryList)){
            return null;
        }
        List<PressingKeyByMonthRespItem> data = new ArrayList<>();

        Map<String,List<PressingKeyCount>> summaryMap = new LinkedHashMap<>();
        Map<String,List<PressingKeyCount>> toolSummaryMap = new LinkedHashMap<>();
        List<String> pressingKeySortList = configs.getPressingKeySortList();
        for (String month : monthList) {
            summaryMap.put(month,new ArrayList<>());
            for (String s : pressingKeySortList) {
                toolSummaryMap.put(month+'-'+s,new ArrayList<>());
            }
        }
        for (Map<String, Object> stringObjectMap : monthSummaryList) {
            String month = stringObjectMap.get("month").toString();
            summaryMap.get(month).add(PressingKeyCount.builder().pressing_key(stringObjectMap.get("pressing_key").toString()).pressing_count(Integer.valueOf(stringObjectMap.get("pressing_count").toString())).build());
        }
        //工具优先时需要查询工具维度汇总信息
        if(PressingKeyQueryTypeEnum.TOOL_FIRST.equals(typeEnum)){
            List<Map<String, Object>> toolMonthSummaryList= adsAppCollectPushSessionPressingKeyDaySummaryDfDAO.queryPressingToolMonthSummary(uid);
            for (Map<String, Object> stringObjectMap : toolMonthSummaryList) {
                String pressing_tool_key =  stringObjectMap.get("pressing_tool_key").toString();
                toolSummaryMap.get(pressing_tool_key).add(PressingKeyCount.builder().pressing_key(stringObjectMap.get("pressing_key").toString()).pressing_count(Integer.valueOf(stringObjectMap.get("pressing_count").toString())).build());
            }
        }
        //构建响应体
        for (Map.Entry<String, List<PressingKeyCount>> stringListEntry : summaryMap.entrySet()) {
            PressingKeyByMonthRespItem pressingKeyByMonthRespItem = new PressingKeyByMonthRespItem();
            String month = stringListEntry.getKey();
            List<PressingKeyCount> month_summary = stringListEntry.getValue();
            pressingKeyByMonthRespItem.setMonth(month);
            pressingKeyByMonthRespItem.setMonth_summary(month_summary);
            //工具优先时构工具汇总信息
            if(PressingKeyQueryTypeEnum.TOOL_FIRST.equals(typeEnum)){
                List<PressingToolCount> tool_summary = new ArrayList<>();
                for (String pressing_tool : pressingKeySortList) {
                    String pressing_tool_key = month + '-' + pressing_tool;
                    List<PressingKeyCount> pressing_key_detail = toolSummaryMap.get(pressing_tool_key);
                    if(CollectionUtils.isNotEmpty(pressing_key_detail)){
                        tool_summary.add(PressingToolCount.builder().pressing_tool(pressing_tool).pressing_key_detail(pressing_key_detail).build());

                    }
                }
                pressingKeyByMonthRespItem.setTool_summary(tool_summary);
            }
            data.add(pressingKeyByMonthRespItem);
        }
        return PressingKeyByMonthResp.builder().data(data).build();
    }

    /**
     * Query pressing key day summary pressing key by day resp.
     *
     * @param pressingKeyByDayReq the pressing key by day req
     * @return the pressing key by day resp
     */
    public PressingKeyByDayResp queryPressingKeyDaySummary(PressingKeyByDayReq pressingKeyByDayReq){
        String type = pressingKeyByDayReq.getType();
        String pressing_tool = pressingKeyByDayReq.getPressing_tool();
        PressingKeyQueryTypeEnum typeEnum = EnumUtils.getEnum(PressingKeyQueryTypeEnum.class, type);
        if(PressingKeyQueryTypeEnum.TOOL_FIRST.equals(typeEnum) && StringUtils.isNotBlank(pressing_tool)){
            return queryPressingKeyDaySummaryToolFirst(pressingKeyByDayReq);
        }
        if(PressingKeyQueryTypeEnum.TIME_FIRST.equals(typeEnum)){
            return queryPressingKeyDaySummaryTimeFirst(pressingKeyByDayReq);
        }
        return null;
    }

    private PressingKeyByDayResp queryPressingKeyDaySummaryTimeFirst(PressingKeyByDayReq pressingKeyByDayReq){
        String uid = pressingKeyByDayReq.getUid();
        String session_year = pressingKeyByDayReq.getSession_year();
        String session_month = pressingKeyByDayReq.getSession_month();
        List<Map<String, Object>> daySummaryOrderList = adsAppCollectPushSessionPressingKeyDaySummaryDfDAO.queryPressingTimeDaySummaryOrderList(uid, session_year, session_month);
        if(CollectionUtils.isEmpty(daySummaryOrderList)){
            return null;
        }
        // 构建工具统计详情map
        Map<String,List<PressingToolCount>> toolSummaryMap = new HashMap<>();
        List<Map<String, Object>> timeDaySummaryList = adsAppCollectPushSessionPressingKeyDaySummaryDfDAO.queryPressingTimeDaySummary(uid, session_year, session_month);
        for (Map<String, Object> stringObjectMap : timeDaySummaryList) {
            String pressing_day_key = stringObjectMap.get("pressing_day_key").toString();
            if(Objects.isNull(toolSummaryMap.getOrDefault(pressing_day_key,null))){
                toolSummaryMap.put(pressing_day_key,new ArrayList<>());
            }
            toolSummaryMap.get(pressing_day_key).add(PressingToolCount.builder().pressing_tool(stringObjectMap.get("pressing_tool").toString()).pressing_tool_count(Integer.valueOf(stringObjectMap.get("pressing_count").toString())).build());
        }

        // 构建输出map
        List<String> dayList = daySummaryOrderList.stream().map(t -> t.get("session_day").toString()).distinct().collect(Collectors.toList());
        Map<String,List<PressingKeyCount>> summaryMap = new LinkedHashMap<>();
        for (String session_day : dayList) {
            summaryMap.put(session_day,new ArrayList<>());
        }
        List<String> pressingKeySortList = configs.getPressingKeySortList();
        for (Map<String, Object> stringObjectMap : daySummaryOrderList) {
            String session_day = stringObjectMap.get("session_day").toString();
            String pressing_key = stringObjectMap.get("pressing_key").toString();
            String pressing_day_key = session_day+'-'+pressing_key;
            List<PressingToolCount> pressingToolCounts = toolSummaryMap.get(pressing_day_key);
            Map<String,PressingToolCount> pressingToolCountsMap = new HashMap<>();
            pressingToolCounts.forEach(t->pressingToolCountsMap.put(t.getPressing_tool(),t));
            List<PressingToolCount> pressingToolCountsSorted= new ArrayList<>();
            for (String pressingKey : pressingKeySortList) {
                PressingToolCount pressingToolCount = pressingToolCountsMap.getOrDefault(pressingKey, null);
                if(Objects.nonNull(pressingToolCount)){
                    pressingToolCountsSorted.add(pressingToolCount);
                }
            }
            summaryMap.get(session_day).add(PressingKeyCount.builder().pressing_key(pressing_key).pressing_key_detail(pressingToolCountsSorted).build());
        }

        // 构建输出list
        List<PressingKeyByDayRespItem>  data = new ArrayList<>();
        for (Map.Entry<String, List<PressingKeyCount>> stringListEntry : summaryMap.entrySet()) {
            String day = stringListEntry.getKey();
            List<PressingKeyCount> day_summary = stringListEntry.getValue();
            PressingKeyByDayRespItem pressingKeyByDayRespItem = new PressingKeyByDayRespItem();
            pressingKeyByDayRespItem.setDay(day);
            pressingKeyByDayRespItem.setDay_summary(day_summary);
            data.add(pressingKeyByDayRespItem);
        }

        return  PressingKeyByDayResp.builder().data(data).build();
    }

    private PressingKeyByDayResp queryPressingKeyDaySummaryToolFirst(PressingKeyByDayReq pressingKeyByDayReq){
        String uid = pressingKeyByDayReq.getUid();
        String session_year = pressingKeyByDayReq.getSession_year();
        String session_month = pressingKeyByDayReq.getSession_month();
        String pressing_tool = pressingKeyByDayReq.getPressing_tool();
        List<Map<String, Object>> pressingToolDaySummaryList = adsAppCollectPushSessionPressingKeyDaySummaryDfDAO.queryPressingToolDaySummary(uid, session_year, session_month, pressing_tool);
        if(CollectionUtils.isEmpty(pressingToolDaySummaryList)){
            return null;
        }
        // 构建输出map
        List<String> dayList = pressingToolDaySummaryList.stream().map(t -> t.get("session_day").toString()).distinct().collect(Collectors.toList());
        Map<String,List<PressingKeyCount>> summaryMap = new LinkedHashMap<>();
        for (String s : dayList) {
            summaryMap.put(s,new ArrayList<>());
        }
        for (Map<String, Object> stringObjectMap : pressingToolDaySummaryList) {
            String session_day = stringObjectMap.get("session_day").toString();
            summaryMap.get(session_day).add(PressingKeyCount.builder().pressing_key(stringObjectMap.get("pressing_key").toString()).pressing_count(Integer.valueOf(stringObjectMap.get("pressing_count").toString())).build());
        }

        //构建输出list
        List<PressingKeyByDayRespItem>  data = new ArrayList<>();
        for (Map.Entry<String, List<PressingKeyCount>> stringListEntry : summaryMap.entrySet()) {
            PressingKeyByDayRespItem pressingKeyByDayRespItem = new PressingKeyByDayRespItem();
            String day = stringListEntry.getKey();
            List<PressingKeyCount> day_summary = stringListEntry.getValue();
            pressingKeyByDayRespItem.setDay(day);
            pressingKeyByDayRespItem.setDay_summary(day_summary);
            data.add(pressingKeyByDayRespItem);
        }
        return PressingKeyByDayResp.builder().data(data).build();
    }


}
