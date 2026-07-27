package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcMobileAccountLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Date;
import java.util.List;

public interface PlcMobileAccountLogMapper {

    /**
     * 查询某个工作手机账号的当前有效日志。
     *
     * <p>这里显式过滤 {@code is_deleted = false}，供“删除账号前先回收旧日志”这条链路复用。</p>
     *
     * @param mobileAccountId 主表账号 ID
     * @return 当前有效日志列表
     */
    @Select({
        "select",
        "`id`, `mobile_account_id`, `staff_user_name`, `mobile_supplier`, `mobile_account`, ",
        "`device_id`, `mobile_number`, `current_sim_slot`, `mobile_number_2`, `created_by`, `updated_by`, `is_deleted`, ",
        "`created_at`, `updated_at`, `invalid_date`, `change_type`",
        "from `plc_mobile_account_log`",
        "where `mobile_account_id` = #{mobileAccountId} and `is_deleted` = false"
    })
    List<PlcMobileAccountLog> selectByMobileAccountId(@Param("mobileAccountId") Long mobileAccountId);

    /**
     * 插入一条工作手机账号操作日志。
     *
     * <p>删除场景下会保存删除前快照，并把 {@code change_type} 标成 DELETE。</p>
     *
     * @param record 日志记录
     * @return 影响行数
     */
    @Insert({
        "insert into `plc_mobile_account_log` (`mobile_account_id`, `staff_user_name`, ",
        "`mobile_supplier`, `mobile_account`, `device_id`, `mobile_number`, `current_sim_slot`, `mobile_number_2`, ",
        "`created_by`, `updated_by`, `is_deleted`, `created_at`, `updated_at`, `change_type`)",
        "values (#{mobileAccountId,jdbcType=BIGINT}, #{staffUserName,jdbcType=VARCHAR}, ",
        "#{mobileSupplier,jdbcType=VARCHAR}, #{mobileAccount,jdbcType=VARCHAR}, ",
        "#{deviceId,jdbcType=VARCHAR}, #{mobileNumber,jdbcType=VARCHAR}, #{currentSimSlot,jdbcType=INTEGER}, #{mobileNumber2,jdbcType=VARCHAR}, ",
        "#{createdBy,jdbcType=VARCHAR}, #{updatedBy,jdbcType=VARCHAR}, ",
        "#{isDeleted,jdbcType=BIT}, #{createdAt,jdbcType=TIMESTAMP}, ",
        "#{updatedAt,jdbcType=TIMESTAMP}, #{changeType,jdbcType=VARCHAR})"
    })
    int insertSelective(PlcMobileAccountLog record);

    /**
     * 将历史日志标记为已删除并回填失效时间。
     *
     * <p>被标记删除后的日志不会再参与“当前有效日志”查询，但仍保留在库里做历史审计。</p>
     *
     * @param id 日志主键
     * @param updatedAt 更新时间
     * @param invalidDate 失效时间
     * @return 影响行数
     */
    @Update({
        "update `plc_mobile_account_log`",
        "set `is_deleted` = true, `updated_at` = #{updatedAt,jdbcType=TIMESTAMP}, ",
        "`invalid_date` = #{invalidDate,jdbcType=TIMESTAMP}",
        "where `id` = #{id,jdbcType=BIGINT}"
    })
    int updateToDeletedById(@Param("id") Long id, @Param("updatedAt") Date updatedAt, @Param("invalidDate") Date invalidDate);
}
