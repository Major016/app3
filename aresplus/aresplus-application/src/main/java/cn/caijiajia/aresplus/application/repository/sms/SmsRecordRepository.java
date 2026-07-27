package cn.caijiajia.aresplus.application.repository.sms;

import cn.caijiajia.aresplus.infrastructure.mapper.PlcSmsRecordMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcSmsRecord;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * SmsRecordRepository
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/8/8
 */
@Slf4j
@Repository
public class SmsRecordRepository {
    @Resource
    private PlcSmsRecordMapper plcSmsRecordMapper;

    /**
     * 根据案件号码和渠道统计数量。
     *
     * @param caseNumber 案件号码，用于查询条件。
     * @param channel 渠道，用于查询条件。
     * @return 返回符合查询条件的案件数量。
     */
   public int countByCaseNumberAndChannel(String caseNumber, String channel){
        return plcSmsRecordMapper.countByCaseNumberAndChannel(caseNumber,channel);
   }
    /**
     * 根据案件号码和模板代码统计数量。
     *
     * @param caseNumber 案件号码，用于查询条件。
     * @param templateCode 模板代码，用于查询条件。
     * @return 返回匹配案件号码和模板代码的记录数量。
     */
   public  int countByCaseNumberAndTemplate(String caseNumber, String templateCode){
       return plcSmsRecordMapper.countByCaseNumberAndTemplate(caseNumber,templateCode);
   }
    /**
     * 统计今天与特定案例编号相关的短信数量。
     *
     * @param caseNumber 案例编号，用于查询相关的短信数量。
     * @return 返回今天内与案例编号相关的短信数量。
     */
    public int countTodaySms(@Param("caseNumber") String caseNumber){
       return plcSmsRecordMapper.countTodaySms(caseNumber);
    }
    /**
     * 根据案件编号和手机号统计今天发送的短信数量。
     *
     * @param caseNumber 案件编号，用于筛选相关的短信。
     * @param phone 手机号，用于筛选发送给特定手机号的短信。
     * @return 返回今天发送给指定手机号的短信数量。
     */
    public int countTodaySmsByPhone(@Param("caseNumber") String caseNumber, @Param("phone") String phone){
       return plcSmsRecordMapper.countTodaySmsByPhone(caseNumber,phone);
    }

    /**
     * 保存短信记录。
     *
     * @param plcSmsRecord PLC短信记录对象，包含短信的详细信息。
     *                     该对象应已经准备好被保存到持久化存储中。
     */
    public void save(PlcSmsRecord plcSmsRecord){
       plcSmsRecordMapper.insertSelective(plcSmsRecord);
    }

}
