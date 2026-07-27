package cn.caijiajia.aresplus.application.repository.sms;

import cn.caijiajia.aresplus.infrastructure.mapper.PlcSmsTemplateMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcSmsTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * SmsTemplateRepository
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/8/8
 */
@Slf4j
@Repository
public class SmsTemplateRepository {
    @Resource
    private PlcSmsTemplateMapper plcSmsTemplateMapper;

    /**
     * 根据ID查找短信模板。
     *
     * @param id 模板的唯一标识符。
     * @return 返回找到的PLC短信模板对象。如果找不到，则返回null。
     */
    public PlcSmsTemplate findById(Long id){
       return plcSmsTemplateMapper.selectByPrimaryKey(id);
    }

}
