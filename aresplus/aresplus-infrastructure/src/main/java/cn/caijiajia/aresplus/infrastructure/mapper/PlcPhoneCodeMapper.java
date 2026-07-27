package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcPhoneCode;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

public interface PlcPhoneCodeMapper extends BaseMapper<PlcPhoneCode> {


    PlcPhoneCode findFirstByTelephoneCode(@Param("phoneCode") String phoneCode);

    /**
     * BY phoneCode查询
     *
     * @param phoneCodeSet phoneCodeSet
     * @return List<PlcPhoneCode>
     */
    List<PlcPhoneCode> selectFirstByTelephoneCode(@Param("phoneCodeSet") Set<String> phoneCodeSet);

    /**
     * 查询所有可联系的电话号码
     * @param isCanContactPerson  isCanContactPerson
     * @return List<String>
     */
    List<String> queryTelephoneCode(@Param("isCanContactPerson") String isCanContactPerson);

    /**
     * 根据phoneCodeParaphrase查询
     *
     * @param phoneCodeParaphrase phoneCode
     * @return String
     */
    String selectCodeByPhoneCodeParaphrase(@Param("phoneCodeParaphrase") String phoneCodeParaphrase);
}