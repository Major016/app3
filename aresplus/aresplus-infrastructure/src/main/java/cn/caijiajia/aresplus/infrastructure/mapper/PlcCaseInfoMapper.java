package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.domain.vo.aiassist.AiAssistCaseInfoVo;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

/**
* @author swordkarel
* @description 针对表【plc_case_info(客户信息)】的数据库操作Mapper
* @createDate 2023-04-11 16:35:33
* @Entity cn.caijiajia.aresplus.infrastructure.domain.PlcCaseInfo
*/
@Component
@Mapper
public interface PlcCaseInfoMapper extends BaseMapper<CaseInfo> {

    CaseInfo selectByCaseNumber(@Param("caseNumber") String caseNumber);

    String selectCaseNumberByUid(@Param("uid") String uid, @Param("tenantCode") String tenantCode);

    /**
     * 根据客户号，查Uid
     *
     * @param caseNumber 客户号
     * @return String
     */
    String selectUidByCaseNumber(@Param("caseNumber") String caseNumber);

    CaseInfo findByUid(@Param("uid") String uid);

    /**
     * 根据uid，查询简要信息
     *
     * @param uidList uidList
     * @return List<CaseInfo>
     */
    List<CaseInfo> findSimpleByUidList(@Param("uidList") Collection<String> uidList);

    List<AiAssistCaseInfoVo> findAiAssistCaseInfoByUserId(@Param("userId") Long userId);


    CaseInfo findByUidAndTenantCode(@Param("uid")String uid, @Param("tenantCode")String tenantCode);

    CaseInfo findByCaseNumberAndTenantCode(@Param("caseNumber") String caseNumber, @Param("tenantCode") String tenantCode);

    List<CaseInfo> findByCaseNumberListForAllot(@Param("caseNumberList") List<String> caseNumberList);

    BigDecimal getTotalOverdueAmount(@Param("caseNumberList") List<String> caseNumberList);

    int batchUpdateAllotStatus(@Param("caseInfoList")List<CaseInfo> caseInfoList);

    /**
     * 根据主键更新数据，可更新null值
     *
     * @param plcCaseInfo plcCaseInfo
     */
    void updateById(CaseInfo plcCaseInfo);

    /**
     * 根据客户号，查询客户信息 返回uid，caseNumber，customerName
     *
     * @param caseNumbers caseNumbers
     * @return List<CaseInfo>
     */
    List<CaseInfo> selectByCaseNumbersForCustomer(@Param("caseNumbers") List<String> caseNumbers);
}




