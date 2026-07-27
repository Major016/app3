package cn.caijiajia.aresplus.application.utils;

import cn.caijiajia.aresplus.domain.vo.caseinfo.AbstractMutiCaseInfoQueryVo;
import cn.caijiajia.aresplus.domain.vo.caseinfo.BaseCaseInfoQueryVo;
import cn.caijiajia.aresplus.domain.vo.caseinfo.MedPersonalCaseInfoQueryVo;
import cn.caijiajia.aresplus.domain.vo.caseinfo.MedTeamCaseInfoQueryVo;
import cn.caijiajia.aresplus.domain.vo.outsource.OutsourceQueryVo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author wudi
 * 字符串转换工具类
 */
public class StringConvertUtils {

    /**
     * SQL 防注入转换
     * @param baseCaseInfoQueryVo
     * @return
     */
    public static BaseCaseInfoQueryVo baseAntiInjection(BaseCaseInfoQueryVo baseCaseInfoQueryVo){
        if(null == baseCaseInfoQueryVo){
            return null;
        }

        if (StringUtils.isNotBlank(baseCaseInfoQueryVo.getApiCustomer())) {
            // %${apiCustomer}%'
            String apiCustomer = baseCaseInfoQueryVo.getApiCustomer();
            apiCustomer =  "%" + apiCustomer + "%";
            baseCaseInfoQueryVo.setApiCustomer(apiCustomer);
        }

        if (StringUtils.isNotBlank(baseCaseInfoQueryVo.getHandworkCode())) {
            // '%${handworkCode}%'
            String handworkCode = baseCaseInfoQueryVo.getHandworkCode();
            handworkCode =  "%" + handworkCode + "%";
            baseCaseInfoQueryVo.setHandworkCode(handworkCode);
        }

        if (CollectionUtils.isNotEmpty(baseCaseInfoQueryVo.getHandworkCodes())) {
            // '%${handworkCodes}%'
            List<String> handworkCodes = baseCaseInfoQueryVo.getHandworkCodes()
                    .stream().map(handworkCode -> "%" + handworkCode + "%")
                    .collect(Collectors.toList());
            baseCaseInfoQueryVo.setHandworkCodes(handworkCodes);
        }

        if (StringUtils.isNotBlank(baseCaseInfoQueryVo.getCustomerName())) {
            // '%${customerName}%'
            String customerName = baseCaseInfoQueryVo.getCustomerName();
            customerName =  "%" + customerName + "%";
            baseCaseInfoQueryVo.setCustomerName(customerName);
        }

        if (StringUtils.isNotBlank(baseCaseInfoQueryVo.getRuleName())) {
            // '%${ruleName}%'
            String ruleName = baseCaseInfoQueryVo.getRuleName();
            ruleName =  "%" + ruleName + "%";
            baseCaseInfoQueryVo.setRuleName(ruleName);
        }

        if (StringUtils.isNotBlank(baseCaseInfoQueryVo.getCustTag())) {
                // '%${custTag}%'
            String custTag = baseCaseInfoQueryVo.getCustTag();
            custTag =  "%" + custTag + "%";
            baseCaseInfoQueryVo.setCustTag(custTag);
        }

        if (StringUtils.isNotBlank(baseCaseInfoQueryVo.getCaseRemark())) {
            // '%${caseRemark}%'
            String caseRemark = baseCaseInfoQueryVo.getCaseRemark();
            caseRemark =  "%" + caseRemark + "%";
            baseCaseInfoQueryVo.setCaseRemark(caseRemark);
        }

        return baseCaseInfoQueryVo;
    }

    /**
     * 模糊查询
     *
     * @param queryVo queryVo
     */
    public static void medMutiAntiInjection(MedTeamCaseInfoQueryVo queryVo) {
        if (null == queryVo) {
            return;
        }

        baseAntiInjection(queryVo);

        // 申请人姓名
        String applyName = queryVo.getApplyName();
        if (StringUtils.isNotBlank(applyName)) {
            queryVo.setApplyName("%" + applyName + "%");
        }
        // 调解员
        String currentCollectorRealName = queryVo.getCurrentCollectorRealName();
        if (StringUtils.isNotBlank(currentCollectorRealName)) {
            queryVo.setCurrentCollectorRealName("%" + currentCollectorRealName + "%");
        }
        // 助理调解员
        String assistCollectorRealName = queryVo.getAssistCollectorRealName();
        if (StringUtils.isNotBlank(assistCollectorRealName)) {
            queryVo.setAssistCollectorRealName("%" + assistCollectorRealName + "%");
        }
    }

    public static AbstractMutiCaseInfoQueryVo mutiAntiInjection(AbstractMutiCaseInfoQueryVo mutiCaseInfoQueryVo){
        if(null == mutiCaseInfoQueryVo){
            return null;
        }

        baseAntiInjection(mutiCaseInfoQueryVo);

        if (StringUtils.isNotBlank(mutiCaseInfoQueryVo.getCurrentCollectorRealName())) {
            // '${currentCollectorRealName}%'
            String currentCollectorRealName = mutiCaseInfoQueryVo.getCurrentCollectorRealName();
            currentCollectorRealName =  currentCollectorRealName + "%";
            mutiCaseInfoQueryVo.setCurrentCollectorRealName(currentCollectorRealName);
        }

        if (StringUtils.isNotBlank(mutiCaseInfoQueryVo.getAssistCollectorRealName())) {
            // ${assistCollectorRealName}%'
            String assistCollectorRealName = mutiCaseInfoQueryVo.getAssistCollectorRealName();
            assistCollectorRealName =  assistCollectorRealName + "%";
            mutiCaseInfoQueryVo.setAssistCollectorRealName(assistCollectorRealName);
        }

        return mutiCaseInfoQueryVo;
    }

    public static OutsourceQueryVo outSourceAntiInjection(OutsourceQueryVo outsourceQueryVo){
        if(null == outsourceQueryVo){
            return null;
        }

        if (StringUtils.isNotBlank(outsourceQueryVo.getApiCustomer())) {
            // %${apiCustomer}%'
            String apiCustomer = outsourceQueryVo.getApiCustomer();
            apiCustomer =  "%" + apiCustomer + "%";
            outsourceQueryVo.setApiCustomer(apiCustomer);
        }

        if (StringUtils.isNotBlank(outsourceQueryVo.getHandworkCode())) {
            // '%${handworkCode}%'
            String handworkCode = outsourceQueryVo.getHandworkCode();
            handworkCode =  "%" + handworkCode + "%";
            outsourceQueryVo.setHandworkCode(handworkCode);
        }

        if (StringUtils.isNotBlank(outsourceQueryVo.getCustomerName())) {
            // '%${customerName}%'
            String customerName = outsourceQueryVo.getCustomerName();
            customerName =  "%" + customerName + "%";
            outsourceQueryVo.setCustomerName(customerName);
        }

        if (StringUtils.isNotBlank(outsourceQueryVo.getCustTag())) {
            // '%${custTag}%'
            String custTag = outsourceQueryVo.getCustTag();
            custTag =  "%" + custTag + "%";
            outsourceQueryVo.setCustTag(custTag);
        }

        if (StringUtils.isNotBlank(outsourceQueryVo.getCurrentCollectorRealName())) {
            // '${currentCollectorRealName}%'
            String currentCollectorRealName = outsourceQueryVo.getCurrentCollectorRealName();
            currentCollectorRealName =  currentCollectorRealName + "%";
            outsourceQueryVo.setCurrentCollectorRealName(currentCollectorRealName);
        }

        if (StringUtils.isNotBlank(outsourceQueryVo.getAssistCollectorRealName())) {
            // ${assistCollectorRealName}%'
            String assistCollectorRealName = outsourceQueryVo.getAssistCollectorRealName();
            assistCollectorRealName =  assistCollectorRealName + "%";
            outsourceQueryVo.setAssistCollectorRealName(assistCollectorRealName);
        }

        if (StringUtils.isNotBlank(outsourceQueryVo.getApiCus())) {
            // '%${apiCus}%'
            String apiCus = outsourceQueryVo.getApiCus();
            apiCus =  "%" + apiCus + "%";
            outsourceQueryVo.setApiCus(apiCus);
        }

        if (StringUtils.isNotBlank(outsourceQueryVo.getApiCnlLst())) {
            // '%${apiCnlLst}%'
            String apiCnlLst = outsourceQueryVo.getApiCnlLst();
            apiCnlLst = "%" +  apiCnlLst + "%";
            outsourceQueryVo.setApiCnlLst(apiCnlLst);
        }

        if (StringUtils.isNotBlank(outsourceQueryVo.getManualFlag())) {
            // '${manualFlag}%'
            String manualFlag = outsourceQueryVo.getManualFlag();
            manualFlag =  manualFlag + "%";
            outsourceQueryVo.setManualFlag(manualFlag);
        }

        return outsourceQueryVo;
    }

    /**
     * 模糊查询处理
     *
     * @param queryVo queryVo
     */
    public static void medAntiInjection(MedPersonalCaseInfoQueryVo queryVo) {
        if (null == queryVo) {
            return;
        }

        baseAntiInjection(queryVo);

        // 申请人姓名
        String applyName = queryVo.getApplyName();
        if (StringUtils.isNotBlank(applyName)) {
            queryVo.setApplyName("%" + applyName + "%");
        }
    }

    /**
     * 仅保留中文
     *
     * @param str str
     * @return String
     */
    public static String filterNotChinese(String str) {
        if (StringUtils.isBlank(str)) {
            return StringUtils.EMPTY;
        }
        // 只保留中文
        return str.replaceAll("[^\\u4e00-\\u9fa5]", "");
    }

}
