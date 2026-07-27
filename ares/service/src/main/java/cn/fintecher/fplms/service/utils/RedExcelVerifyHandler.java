package cn.fintecher.fplms.service.utils;

import cn.afterturn.easypoi.excel.entity.result.ExcelVerifyHandlerResult;
import cn.afterturn.easypoi.handler.inter.IExcelVerifyHandler;
import cn.fintecher.fplms.entity.domain.PlcRedAlert;
import cn.fintecher.fplms.service.model.PlcRedModel;
import cn.fintecher.fplms.service.repository.PlcRedAlertRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

@Component
public class RedExcelVerifyHandler implements IExcelVerifyHandler<PlcRedModel> {


    @Autowired
    private PlcRedAlertRepository redAlertRepository;


    private final ThreadLocal<List<PlcRedModel>> threadLocal = new ThreadLocal<>();


    @Override
    public ExcelVerifyHandlerResult verifyHandler(PlcRedModel plcRedModel) {
        StringJoiner joiner = new StringJoiner(",");
        boolean isNotNull = true;
        // check
        if(null==plcRedModel.getContValue()){
            joiner.add(" 【手机号码】为空");
            isNotNull=false;
        }else if (!CheckVerifyUtils.isChinaPhoneLegal(plcRedModel.getContValue())){
            joiner.add(" 【手机号码】错误请正确填写");
            isNotNull=false;
        }
        if(null==plcRedModel.getUnitName()){
            joiner.add(" 【单位名称】为空");
            isNotNull=false;
        }else if (plcRedModel.getUnitName().length()>100){
            joiner.add(" 【单位名称】超出长度限制，现在长度位:"+plcRedModel.getUnitName().length()+"位");
            isNotNull=false;
        }
        if(isNotNull){
            PlcRedAlert plredModel = redAlertRepository.findByContValueAndUnitNameAndDeleteStatus(plcRedModel.getContValue(), plcRedModel.getUnitName(),"0");
            if(null!=plredModel){
                plcRedModel.setId(plredModel.getId());
                joiner =  new StringJoiner(",");
            }
        }
        if(null==plcRedModel.getAgilityType()){
            joiner.add(" 【敏感类型】错误请正确填写");
        }
        if(null==plcRedModel.getFromSource()){
            joiner.add(" 【数据来源】不能为空");
        }
        List<PlcRedModel> threadLocalVal = threadLocal.get();
        if (threadLocalVal == null) {
            threadLocalVal = new ArrayList<>();
        }
        StringJoiner finalJoiner = joiner;
        threadLocalVal.forEach(e -> {
            if(StringUtils.isNotEmpty(plcRedModel.getContValue())&&StringUtils.isNotEmpty(plcRedModel.getUnitName())) {
                if (e.getContValue().equals(plcRedModel.getContValue())) {
                    int lineNumber = e.getRowNum() + 1;
                    finalJoiner.add("数据【电话号码】:" + e.getContValue() + "与第" + lineNumber + "行重复");
                }
                if (e.getUnitName().equals(plcRedModel.getUnitName())) {
                    int lineNumber = e.getRowNum() + 1;
                    finalJoiner.add("数据【单位名称】:" + e.getUnitName() + "与第" + lineNumber + "行重复");
                }
            }
        });
        // 添加本行数据对象到ThreadLocal中
        threadLocalVal.add( plcRedModel);
        threadLocal.set(threadLocalVal);
        if (finalJoiner.length() != 0) {
            return new ExcelVerifyHandlerResult(false, joiner.toString());
        }
        return new ExcelVerifyHandlerResult(true);
    }


}
