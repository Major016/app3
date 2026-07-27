package cn.caijiajia.aresplus.application.repository.call;

import cn.caijiajia.aresplus.infrastructure.mapper.PlcRedAlertMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcRedAlert;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcRedAlertExample;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * dengyuanshuai
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/8/9
 */
@Slf4j
@Repository
public class PlcRedAlertRepository {
    @Resource
    private PlcRedAlertMapper plcRedAlertMapper;

    /**
     * 根据手机号查询对应的PlcRedAlert列表。
     *
     * @param mobile 用户的手机号码，用于查询与之相关联的PlcRedAlert记录。
     * @return 返回一个PlcRedAlert对象的列表，这些对象与指定的手机号相关联。
     */
    public List<PlcRedAlert> findByContValue(String mobile){
        PlcRedAlertExample plcRedAlertExample = new PlcRedAlertExample();
        plcRedAlertExample.createCriteria()
                .andContValueEqualTo(mobile)
                .andDeleteStatusEqualTo("0");
        return plcRedAlertMapper.selectByExample(plcRedAlertExample);
    }
}
