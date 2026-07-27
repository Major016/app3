package cn.caijiajia.aresplus.application.repository.alarm;

import cn.caijiajia.aresplus.infrastructure.mapper.PlcAlarmLogMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcAlarmLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * PlcAlarmLogRepository
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/8/9
 */
@Slf4j
@Repository
public class PlcAlarmLogRepository {
    @Resource
    private PlcAlarmLogMapper plcAlarmLogMapper;

    /**
     * 保存报警日志。
     *
     * @param plcAlarmLog 报警日志对象，包含报警的详细信息。
     *                    该对象应已经准备好被保存到持久化存储中。
     */
    public void save(PlcAlarmLog plcAlarmLog){
        plcAlarmLogMapper.insertSelective(plcAlarmLog);
    }

}
