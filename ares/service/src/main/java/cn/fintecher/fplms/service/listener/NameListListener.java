package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.common.enums.ChannelType;
import cn.fintecher.fplms.common.enums.StrategyEliminateType;
import cn.fintecher.fplms.common.utils.EnumUtil;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.Personal;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import cn.fintecher.fplms.service.model.NameListEliminateModel;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.PersonalRepository;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 名单剔除excel监听
 */
@Component
public class NameListListener extends AnalysisEventListener<NameListEliminateModel> {
    private static final Logger logger = LoggerFactory.getLogger(NameListListener.class);

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private PersonalRepository personalRepository;

    public static final List<String> errors = new ArrayList<>();

    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");

    @Override
    public void invoke(NameListEliminateModel model, AnalysisContext analysisContext) {
        logger.debug("解析到一条数据:{}", model);
        Personal byPersonalNo = null;
        if (model.getId() == null) {
            errors.add("第" + (analysisContext.readRowHolder().getRowIndex()-1) + "行【序号】为空");
            return;
        }
        if (model.getCustNo() == null) {
            errors.add("第" + (analysisContext.readRowHolder().getRowIndex()-1) + "行【客户号】为空");
            return;
        }else{
            byPersonalNo = personalRepository.findByPersonalNo(model.getCustNo());
            if(byPersonalNo == null){
                errors.add("第" + (analysisContext.readRowHolder().getRowIndex()-1) + "行【客户号】：" + model.getCustNo() +"，在系统中不存在");
                return;
            }
        }
        if (StringUtils.isBlank(model.getCaseNumber())) {
            errors.add("第" + (analysisContext.readRowHolder().getRowIndex()-1) + "行【账户号】为空");
            return;
        } else {
            Optional<CaseInfo> one = caseInfoRepository.findOne(QCaseInfo.caseInfo.caseNumber.eq(model.getCaseNumber()));
            if (!one.isPresent()) {
                errors.add("第" + (analysisContext.readRowHolder().getRowIndex()-1) + "行【账户号】【" + model.getCaseNumber() + "】在系统中不存在");
                return;
            }else {
//                if(!one.get().getPersonal().getPersonalNo().equals(byPersonalNo.getPersonalNo())){
//                    errors.add("第" + (analysisContext.readRowHolder().getRowIndex()-1) + "行【账户号】与【客户号】不匹配：" + model.getCaseNumber() + "，"+model.getCustNo());
//                    return;
//                }
            }
        }
        if(StringUtils.isEmpty(model.getChannelType())){
            errors.add("第" + (analysisContext.readRowHolder().getRowIndex()-1) + "行【剔除渠道】为空");
            return;
        }else {
            ChannelType[] values = ChannelType.values();
            boolean flag = false;
            for (ChannelType channelType : values) {
                String nameByEnum = EnumUtil.getNameByEnum(channelType);
                if(nameByEnum.equals(model.getChannelType())){
                    flag = true;
                    break;
                }
            }
            if(!flag){
                errors.add("第" + (analysisContext.readRowHolder().getRowIndex()-1) + "行【剔除渠道："+model.getChannelType()+"】不合法");
                return;
            }
        }
        if(StringUtils.isEmpty(model.getEffectiveTime())){
            errors.add("第" + (analysisContext.readRowHolder().getRowIndex()-1) + "行【有效日期】为空");
            return;
        }else{
            try {
                sdf.parse(model.getEffectiveTime());
            } catch (ParseException e) {
                errors.add("第" + (analysisContext.readRowHolder().getRowIndex()-1) + "行【日期格式】不正确，只能为yyyy/MM/dd");
                return;
            }
        }
        if(StringUtils.isEmpty(model.getRemark())){
            errors.add("第" + (analysisContext.readRowHolder().getRowIndex()-1) + "行【剔除原因】为空");
            return;
        }
        if(StringUtils.isEmpty(model.getStrategyEliminateType())){
            errors.add("第" + (analysisContext.readRowHolder().getRowIndex()-1) + "行【剔除类型】为空");
            return;
        }else {
            if(( model.getChannelType().equals(EnumUtil.getNameByEnum(ChannelType.ALL))
                    || model.getChannelType().equals(EnumUtil.getNameByEnum(ChannelType.SELF))
                    || model.getChannelType().equals(EnumUtil.getNameByEnum(ChannelType.OUTER))
                    || model.getChannelType().equals(EnumUtil.getNameByEnum(ChannelType.LAWSUIT))
                    || model.getChannelType().equals(EnumUtil.getNameByEnum(ChannelType.ROBOT)) )
                    && !model.getStrategyEliminateType().equals(EnumUtil.getNameByEnum(StrategyEliminateType.AUTO_ELIMINATE))){
                errors.add("第" + (analysisContext.readRowHolder().getRowIndex()-1) + "行【剔除渠道】与【剔除类型】不匹配");
                return;
            }
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {

    }
}
