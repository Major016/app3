package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

/**
 * @Author: qijigui
 * @Date: 2018-09-07 16:06
 * @Description:
 */

public interface ConstantConfigRepository extends JpaRepository<ConstantConfig, Long>, QuerydslPredicateExecutor<ConstantConfig> {

    @Query(value = "SELECT param_value from plc_constant_config where param_status='1' and parent_param_code=?1 ",nativeQuery = true)
    String findParamValue(String s);

    /**
     * 根据一级常量Code查询下一级常量名称
     *
     * @param parentParamCode
     * @return List<String>
     */
    @Query(value = "SELECT param_name from plc_constant_config " +
            "where param_status = '1' and parent_param_code = ?1", nativeQuery = true)
    List<String> findParamName(String parentParamCode);

    @Query(value = "SELECT param_value from plc_constant_config where param_status='1' and param_code=?1 ",nativeQuery = true)
    String findParamValueByCode(String s);

    @Query(value = "SELECT param_value from plc_constant_config where param_status='1' and param_code=?1 ",nativeQuery = true)
    String findByParamCode(String paramCode);

    @Query(value = "SELECT param_name from plc_constant_config where param_status='1' and param_code=?1 ",nativeQuery = true)
    String findParamNameByCode(String s);

    @Query(value = "SELECT id, param_code, param_name, param_status, param_value, description, parent_param_code, operator_id, operator_real_name, created_at, updated_at from plc_constant_config where param_status='1' and parent_param_code=?1 order by param_value desc ",nativeQuery = true)
    List<ConstantConfig> findByParentParamCode(String parentParamCode);

    @Query(value = " select parent_param_code from plc_constant_config where param_value= ?1  and parent_param_code <> 'rule01' and param_status = 1 limit 1",nativeQuery = true)
    String findRuleCodeGroupByRuleCode(String paramValue);

    @Query(value = "SELECT id, param_code, param_name, param_status, param_value, description, parent_param_code, operator_id, operator_real_name, created_at, updated_at from plc_constant_config where param_code in (?1) and param_status='1' ", nativeQuery = true)
    List<ConstantConfig> findByParamCodes(List<String> paramCodes);

    ConstantConfig findByParamCodeAndParamStatus(String paramCode, int status);

    /**
     * 根据父级Code+名称查询
     *
     * @param parentParamCode parentParamCode
     * @param paramName paramName
     * @return String
     */
    @Query(value = "SELECT param_code from plc_constant_config " +
            "where parent_param_code = ?1 and param_name = ?2 and param_status = 1 limit 0,1",nativeQuery = true)
    String queryByParentParamCodeAndParamName(String parentParamCode, String paramName);

    @Query(value = "SELECT param_name from plc_constant_config where param_status='1' and param_code=?1 and parent_param_code='ibRouteCode' limit 1 ",nativeQuery = true)
    String findParamNameByParamCodeAndParentParamCode(String paramCode);

    /**
     * 根据code获取vaule
     * @param paramCode
     * @return
     */
    @Query(value = "SELECT param_value from plc_constant_config where param_status='1' and param_code=?1 and parent_param_code='ibRouteCode' limit 1 ",nativeQuery = true)
    String findParamNameByParamCodeAndParentParamValue(String paramCode);


    @Query(value = "SELECT * from plc_constant_config where param_status='1' and param_value=?1 and parent_param_code='ibRouteCode' limit 1 ",nativeQuery = true)
    ConstantConfig findInfoByParamValueAndParentParamCode(String paramCode);

}
