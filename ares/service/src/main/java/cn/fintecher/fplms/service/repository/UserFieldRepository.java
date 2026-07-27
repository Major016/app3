package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.UserField;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;
import java.util.Map;


public interface UserFieldRepository extends JpaRepository<UserField, Long>, QuerydslPredicateExecutor<UserField> {

    /**
     * 根据code+value查询
     *
     * @param fieldCode fieldCode
     * @param fieldValue fieldValue
     * @return List<Long>
     */
    @Query(value = "select distinct user_id from plc_user_field where field_code = ?1 and field_value = ?2", nativeQuery = true)
    List<Long> queryUserIdByFieldCodeAndFieldValue(String fieldCode, String fieldValue);

    /**
     * 根据code+value查询
     *
     * @param fieldCode
     * @param fieldValues
     * @return List<Long>
     */
    @Query(value = "select distinct user_id from plc_user_field where field_code = ?1 and field_value in ?2", nativeQuery = true)
    List<Long> queryUserIdByFieldCodeAndFieldValue(String fieldCode, List<String> fieldValues);

    List<UserField> findByUserIdAndFieldCode(Long userId, String fieldCode);

    List<UserField> findByUserId(Long userId);

    @Query(value = "select\n" +
            "f.id as id, c.field_code as fieldCode, c.field_name as fieldName, f.field_value as fieldValue, is_parent as isParent, parent_code as parentCode\n" +
            "from plc_user_field_config c\n" +
            "left join plc_user_field f \n" +
            "on c.field_code = f.field_code and f.user_id = ?1\n" +
            "where c.is_deleted = 0\n" +
            "and c.page = ?2\n" +
            "order by sort",nativeQuery = true)
    List<Map<String, String>> getFields(Long userId, String page);

}
