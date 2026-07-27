package cn.caijiajia.collectionmeasure.application.service.compute;

import cn.caijiajia.collectionmeasure.application.utils.MathUtil;
import cn.caijiajia.collectionmeasure.application.utils.StringConvertUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.CommonFlag;
import cn.caijiajia.collectionmeasure.domain.enums.RecordStatusEnum;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.collectionmeasure.domain.measure.ComputeIndexResult;
import cn.caijiajia.collectionmeasure.dto.req.ComputeExpressionInfoReq;
import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasureIndexInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureIndexInfo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureIndexInfoExample;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlan;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 计算表达式服务实现
 * @author Vinson
 * @version 1.0
 * @date 2023/7/18 20:41
 */

@Slf4j
@Service
public class ComputeExpressionService {

    @Resource
    private MeasureIndexInfoDAO measureIndexInfoDao;

    /**
     * 表达式编译
     * @param req
     * @return
     */
    public void expressionCompile(ComputeExpressionInfoReq req) {
        // 公式及子指标校验
        ComputeIndexResult indexResult = checkSubIndexCode(req.getExpressionStr());
        if (StringUtils.isNotBlank(indexResult.getIndexErrMsg()) || StringUtils.isBlank(indexResult.getExpression())) {
            log.info("加工公式的子指标非法：错误原因为{}，替换后的表达式为{}", indexResult.getIndexErrMsg(), indexResult.getExpression());
            throw new CjjClientException(ResponseCode.EXPRESSION_STR_COMPILE_ERROR.getCode(), "加工公式不完整或不符合，请重新修改");
        }
    }

    /**
     * 公式校验子指标
     * @param expressionStr
     * @return
     */
    public ComputeIndexResult checkSubIndexCode(String expressionStr) {
        ComputeIndexResult indexResult = new ComputeIndexResult();
        // 1、解析表达式为子指标
        List<String> indexNames = StringConvertUtil.expressionSplit(expressionStr);
        if (CollectionUtils.isEmpty(indexNames)){
            indexResult.setIndexErrMsg("加工公式不完整或不符合，请重新修改；");
            return indexResult;
        }
        // 1.1 是否均有效存在
        StringBuilder indexErrMsg = new StringBuilder();
        List<String> distinctNameList = indexNames.stream().distinct().collect(Collectors.toList());
        MeasureIndexInfoExample example = new MeasureIndexInfoExample();
        example.createCriteria().andIndexNameIn(distinctNameList).andStatusEqualTo(RecordStatusEnum.ENABLE.name());
        List<MeasureIndexInfo> subIndexInfos = measureIndexInfoDao.selectByExample(example);
        if (CollectionUtils.isEmpty(subIndexInfos) || distinctNameList.size() != subIndexInfos.size()) {
            indexErrMsg.append("请检查公式的子指标").append(indexNames).append("是否均存在；");
        }else {
            // 获取子指标的最高层级
            Map<String, String> indexMap = new HashMap<>();
            Map<String, Object> codeParamMap = new HashMap<>();
            for (MeasureIndexInfo item : subIndexInfos) {
                indexMap.put(item.getIndexName(), item.getIndexCode());
                codeParamMap.put(item.getIndexCode(), MathUtil.random(item.getIndexType()));
            }
            // 2、公式中子指标替换为code
            String expCodeName = StringConvertUtil.expCodeNameConvert(expressionStr, indexMap);
            String expStr = expCodeName.replaceAll(Constants.SINGLE_QUOTA,"");
            // 编译公式
            if (StringUtils.isBlank(expStr)) {
                log.info("加工公式为空，待编译公式：{}", expStr);
                throw new CjjClientException(ResponseCode.EXPRESSION_STR_COMPILE_ERROR.getCode(), "加工公式不完整或不符合，请重新修改");
            }
            // 公式执行
            ComputeContextInfo context = ComputeContextInfo.builder()
                    .expression(expStr)
                    .paramsMap(codeParamMap)
                    .cached(true).build();
            String retStr = AviatorExecutor.compileExp(context);
            if (!CommonFlag.YES.name().equals(retStr)){
                throw new CjjClientException(ResponseCode.EXPRESSION_STR_COMPILE_ERROR.getCode(), ResponseCode.EXPRESSION_STR_COMPILE_ERROR.getMsg());
            }
            // set表达式
            indexResult.setExpression(expCodeName);
        }
        indexResult.setIndexErrMsg(indexErrMsg.toString());
        return indexResult;
    }

    /**
     * 处理表达式指标代码名称
     * @param plan
     * @return
     */
    public void setIndexCodeNameMap(MeasurePlan plan) {
        List<String> indexCodes = StringConvertUtil.expressionSplit(plan.getExpression());
        if (CollectionUtils.isEmpty(indexCodes)){
            log.warn("方案公式的子指标不合法；{}", plan);
            return ;
        }
        // 1.1 是否均有效存在
        List<String> distinctCodeList = indexCodes.stream().distinct().collect(Collectors.toList());
        MeasureIndexInfoExample example = new MeasureIndexInfoExample();
        example.createCriteria().andIndexCodeIn(distinctCodeList);
        List<MeasureIndexInfo> indexInfos = measureIndexInfoDao.selectByExample(example);
        if (CollectionUtils.isEmpty(indexInfos)) {
            return ;
        }
        Map<String, String> codeNameMap = new HashMap<>();
        for (MeasureIndexInfo self : indexInfos) {
            codeNameMap.put(self.getIndexCode(), self.getIndexName());
        }
        // 2、公式中子指标替换为code并赋值
        plan.setExpression(StringConvertUtil.expCodeNameConvert(plan.getExpression(), codeNameMap));
    }
}
