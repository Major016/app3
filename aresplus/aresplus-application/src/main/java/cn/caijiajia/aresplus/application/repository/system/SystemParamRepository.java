package cn.caijiajia.aresplus.application.repository.system;

import cn.caijiajia.aresplus.dto.enums.CommonState;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcSystemParamMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcSystemParam;
import cn.caijiajia.collectionbase.common.SystemParamKey;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 系统参数
 *
 * @author shijianpeng
 */
@Slf4j
@Repository
public class SystemParamRepository {
    @Resource
    private PlcSystemParamMapper plcSystemParamMapper;

    /**
     * 获取Code、ValueMap
     *
     * @param paramCodeList codeList
     * @return Map<String, String>
     */
    public Map<String, String> getCodeAndValueMap(List<String> paramCodeList) {
        // 批量查询
        List<PlcSystemParam> plcSystemParamList = this.selectSimpleByParamCode(paramCodeList, CommonState.ENABLED);
        if (CollectionUtils.isEmpty(plcSystemParamList)) {
            return new HashMap<>(0);
        }
        // 转化Map：key为ParamCode，Value为ParamValue
        return plcSystemParamList.stream()
                .collect(Collectors.toMap(PlcSystemParam::getParamCode, PlcSystemParam::getParamValue, (k1, k2) -> k2));
    }

    /**
     * 根据CodeList查询
     *
     * @param paramCodeList code
     * @param commonState   状态
     * @return List<PlcSystemParam>
     */
    public List<PlcSystemParam> selectSimpleByParamCode(List<String> paramCodeList, CommonState commonState) {
        return plcSystemParamMapper.selectSimpleByParamCode(paramCodeList, commonState.name());
    }

    /**
     * 根据Code查询
     *
     * @param paramCode code
     * @return PlcSystemParam
     */
    public String findParamValueByParamCode(String paramCode) {
        return plcSystemParamMapper.findParamValueByParamCode(paramCode);
    }

    /**
     * 临时密码登录-人脸登录连续失败次数配置
     *
     * @return int
     */
    public int getTemporaryPasswordFaceLoginFailCount() {
        // 临时密码登录-人脸登录连续失败次数配置
        String failTimesStr = this.findParamValueByParamCode(SystemParamKey.TEMPORARY_PASSWORD_FACE_LOGIN_FAIL_COUNT);
        int failTimes;
        try {
            failTimes = Integer.parseInt(failTimesStr);
        } catch (NumberFormatException e) {
            log.error("parse error,paramCode:{}", SystemParamKey.TEMPORARY_PASSWORD_FACE_LOGIN_FAIL_COUNT, e);
            failTimes = 3;
        }
        return failTimes;
    }

    /**
     * 获取经办当日发起线下还款预约次数限制
     *
     * @return int
     */
    public int getUserOfflineRepaySubmitLimit() {
        String paramValue = this.findParamValueByParamCode(SystemParamKey.USER_OFFLINE_REPAY_SUBMIT_LIMIT);
        try {
            return Integer.parseInt(paramValue);
        } catch (NumberFormatException e) {
            log.error("parse error,paramValue:{}", paramValue, e);
            return 3; // 默认值
        }
    }
}
