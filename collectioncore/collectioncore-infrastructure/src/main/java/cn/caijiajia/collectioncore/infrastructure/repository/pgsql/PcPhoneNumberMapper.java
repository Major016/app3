package cn.caijiajia.collectioncore.infrastructure.repository.pgsql;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcPhoneMsg;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcPhoneNumber;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author pengfeng
 * @version 1.0
 * @date 2024/06/13
 */
public interface PcPhoneNumberMapper extends BaseMapper<PcPhoneNumber> {
    @Select({
            "<script>",
            " select iccid,phone_number as phoneNumber from t_pc_phone_number where  " +
            " phone_number in " +
                    " <foreach collection='phoneNumber' item='item' open='(' separator=',' close=')'>" +
                    " #{item}" +
                    " </foreach>",
            "</script>"
    })
    List<PcPhoneNumber> getIcCidByPhoneNum(@Param("phoneNumber") List<String> phoneNumber);
}
