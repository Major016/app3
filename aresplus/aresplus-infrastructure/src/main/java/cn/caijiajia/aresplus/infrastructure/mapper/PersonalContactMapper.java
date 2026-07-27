package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PersonalContact;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PersonalContactMapper extends BaseMapper<PersonalContact> {


    List<PersonalContact> findByContValue(@Param("mobileNo") String mobileNo);

    /**
     * 根据联系人号码查询案件号
     *
     * @param contValue 联系人号码
     * @return List<String>
     */
    List<String> selectCaseNumberByContValue(@Param("contValue") String contValue);

    PersonalContact selectByPrimaryKey(@Param("id") Long id);

    List<PersonalContact> findByCaseNumber(@Param("caseNumber") String caseNumber);

    List<PersonalContact> findByCaseNumberAndContValueAndContactRelation(@Param("caseNumber") String caseNumber,
                                                                         @Param("contValue") String contValue,
                                                                         @Param("contactRelation") String contactRelation);

    List<PersonalContact> findByCaseNumberAndContValue(@Param("caseNumber") String caseNumber,
                                                                         @Param("contValue") String contValue);

    /**
     * 根据客户号、联系人号码查询
     *
     * @param caseNumber 客户号
     * @param contValues 联系人号码
     * @return List<PersonalContact>
     */
    List<PersonalContact> findByCaseNumberAndContValues(@Param("caseNumber") String caseNumber,
                                                        @Param("contValues") List<String> contValues);

    PersonalContact findByContactServiceId(@Param("contactServiceId") String contactServiceId);

    int insertSelective(PersonalContact record);

    /**
     * 更新联系人的显示顺序
     * @param contactId contactId
     * @param displayOrderScore displayOrderScore
     */
    void updateRelationScore(@Param("id")Long contactId, @Param("displayOrderScore")BigDecimal displayOrderScore);

    /**
     * 根据客户号查询联系人
     * @param caseNumbers caseNumbers
     * @return List<PersonalContact>
     */
    List<PersonalContact> findByCaseNumbers(@Param("caseNumbers") List<String> caseNumbers);

    /**
     * 根据客户号查询所有类型的联系人
     * @param caseNumbers caseNumbersc
     * @return List<PersonalContact>
     */
    List<PersonalContact> findAllByCaseNumbers(@Param("caseNumbers") List<String> caseNumbers);

    /**
     * 根据客户号查询所有类型的联系人 因为一键多呼数据量很多，所以只取部分字段
     * @param caseNumbers caseNumbers
     * @return List<PersonalContact>
     */
    List<PersonalContact> findAllByCaseNumbersMultiCall(@Param("caseNumbers")List<String> caseNumbers);

    /**
     * 根据客户号查询所有类型的联系人 因为一键多呼数据量很多，所以只取部分字段
     * @param caseNumbers caseNumbers
     * @return List<PersonalContact>
     */
    List<PersonalContact> findByCaseNumbersMultiCall(@Param("caseNumbers") List<String> caseNumbers);

    /**
     * 根据客户号查询最新的本人(注册号码)
     *
     * @param caseNumber 客户号
     * @return String
     */
    String selectSelfMobile(@Param("caseNumber") String caseNumber);

    /**
     * 根据客户号、手机号码、号码关系查询
     *
     * @param caseNumber      客户号
     * @param contValue       手机号码
     * @param contactRelation 号码关系
     * @return Long
     */
    Long selectIdByPhoneAndContactRelation(@Param("caseNumber") String caseNumber,
                                           @Param("contValue") String contValue,
                                           @Param("contactRelation") String contactRelation);

    /**
     * 根据客户号、手机号码、号码关系（排除）查询
     *
     * @param caseNumber      客户号
     * @param contValue       手机号码
     * @param contactRelation 号码关系（排除）
     * @return Long
     */
    Long selectIdByPhoneExcludeRelation(@Param("caseNumber") String caseNumber,
                                        @Param("contValue") String contValue,
                                        @Param("contactRelation") String contactRelation);


    PersonalContact selectLatestSelfMobileByCaseNumber(String caseNumber);
}