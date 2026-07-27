package cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle;

import cn.caijiajia.collectioncore.common.req.SmsRecordByUidsReq;
import cn.caijiajia.collectioncore.common.req.SmsRecordReq;
import cn.caijiajia.collectioncore.common.resp.SmsRecordResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.SmsChatRecordMain;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.utils.DateUtils;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.SelectProvider;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;


import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/08
 */

public interface SmsChatRecordMainMapper extends BaseMapper<SmsChatRecordMain> {

    /**
     * 按条件选择
     *
     * @param req 要求
     * @return 列表<SMS 记录 resp>
     */
    List<SmsRecordResp> selectByConditions(SmsRecordReq req);

    /**
     * 根据uids查询短信记录
     * @param req SmsRecordByUidsReq
     * @return List<SmsRecordResp>
     */
    List<SmsRecordResp> selectByConditionsByUids(SmsRecordByUidsReq req);
}
