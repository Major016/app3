package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.entity.managentment.SystemParam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Author: SunHao
 * @Description:
 * @Date 2018/9/5.
 */
public interface SystemParamRepository extends JpaRepository<SystemParam, Long>, QuerydslPredicateExecutor<SystemParam> {
    @Query(value = "select IFNULL(param_value,'') from plc_constant_config " +
            "where param_code = ?1 ", nativeQuery = true)
    String findParamValueByParamCode(String s);

    @Query(value = "select IFNULL(param_value,'') from plc_system_param " +
            "where param_code = ?1 ", nativeQuery = true)
    String getSystemParamByParamCode(String s);

    SystemParam findFirstByParamCodeAndParamStatus(String paramCode, CommonState paramStatus);
}
