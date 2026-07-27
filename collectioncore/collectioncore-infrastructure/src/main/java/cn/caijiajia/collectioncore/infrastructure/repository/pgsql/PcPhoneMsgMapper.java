package cn.caijiajia.collectioncore.infrastructure.repository.pgsql;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcPhoneMsg;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/11
 */
public interface PcPhoneMsgMapper extends BaseMapper<PcPhoneMsg> {

    @Select("select count(*) from t_pc_phone_msg where send_or_receive_date>=#{yesterday} and send_or_receive_date<#{today} and tenant_id =#{tenantId}")
    long countToday(@Param("today") Long today, @Param("yesterday") Long yesterday, @Param("tenantId") String tenantId);

    @Select("select phone_msg_id as phoneMsgId,tenant_id as tenantId,imei,device_owner_id as deviceOwnerId," +
            "phone,device_phone as devicePhone,msg_content as msgContent,send_or_receive_date as sendOrReceiveDate," +
            "is_send as isSend from t_pc_phone_msg where send_or_receive_date>=#{yesterday} and send_or_receive_date<#{today} and tenant_id =#{tenantId} order by phone_msg_id desc limit #{pageSize} OFFSET #{startIndex}")
    List<PcPhoneMsg> loadByCondition(@Param("today") Long today, @Param("yesterday") Long yesterday, @Param("startIndex") Integer startIndex, @Param("pageSize") Integer pageSize,@Param("tenantId") String tenantId);


    @Select("select is_send as isSend,send_or_receive_date as sendOrReceiveDate,phone_msg_id as phoneMsgId from t_pc_phone_msg where send_or_receive_date >=#{startOfDay} and send_or_receive_date <=#{endOfDay} and phone =#{phone}  order by send_or_receive_date desc")
    List<PcPhoneMsg> listByPhoneAndTime(@Param("startOfDay") long startOfDay, @Param("endOfDay") long endOfDay, @Param("phone") String phone);

    @Select({
            "<script>",
            " select send_or_receive_date as sendOrReceiveDate,msg_content as msgContent,phone,device_phone as devicePhone from t_pc_phone_msg where send_or_receive_date >=#{startOfDay} and is_send = false " +
            " and phone in " +
                    " <foreach collection='anis' item='item' open='(' separator=',' close=')'>" +
                    " #{item}" +
                    " </foreach>" +
                    " and device_phone in " +
                    " <foreach collection='dnis' item='item' open='(' separator=',' close=')'>" +
                    " #{item}" +
                    " </foreach>",
            " order by send_or_receive_date desc ",
            "</script>"
    })
    List<PcPhoneMsg> listByPhoneAndNow(@Param("startOfDay") long startOfDay, @Param("anis") List<String> anis, @Param("dnis") List<String> dnis);

    /**
     * 统计短信计费次数
     *
     * @param startOfDay  开始日期
     * @param devicePhone sim卡号
     * @param createBy    账号
     * @return count
     */
    @Select("select  " +
            "  sum(case " +
            "      when length(msg_content) <= 70 then 1 " +
            "      else FLOOR(length(msg_content) / 67) + 1" +
            "      end) Billing_sms " +
            "from t_pc_phone_msg " +
            "where send_or_receive_date >= #{startOfDay} " +
            "and is_send = true " +
            "and (device_phone = #{devicePhone} or (create_by = #{createBy} and device_phone is null))")
    Long countByDevicePhoneOrCreateBy(@Param("startOfDay") long startOfDay, @Param("devicePhone") String devicePhone, @Param("createBy") String createBy);

    /**
     * 统计短信计费次数
     *
     * @param startOfDay  开始日期
     * @param devicePhone sim卡号
     * @return count
     */
    @Select("select  " +
            "  sum(case " +
            "      when length(msg_content) <= 70 then 1 " +
            "      else FLOOR(length(msg_content) / 67) + 1" +
            "      end) Billing_sms " +
            "from t_pc_phone_msg " +
            "where send_or_receive_date >= #{startOfDay} " +
            "and is_send = true " +
            "and device_phone = #{devicePhone}")
    Long countByDevicePhone(@Param("startOfDay") long startOfDay, @Param("devicePhone") String devicePhone);
}
