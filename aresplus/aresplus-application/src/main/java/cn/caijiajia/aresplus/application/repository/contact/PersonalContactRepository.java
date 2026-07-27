package cn.caijiajia.aresplus.application.repository.contact;

import cn.caijiajia.aresplus.infrastructure.mapper.PersonalContactMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PersonalContact;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/8/8
 */
@Repository
public class PersonalContactRepository {
    @Autowired
    private PersonalContactMapper personalContactMapper;

    public PersonalContact findById(Long id){
        Condition<PersonalContact> condition = new Condition<>(PersonalContact.class);
        condition.and().andEqual(PersonalContact::getId,id);
       return personalContactMapper.findOne(condition);
    }

    public List<PersonalContact> findByCaseNumberAndContValue(String caseNumber, String phone) {
        return personalContactMapper.findByCaseNumberAndContValue(caseNumber,  phone);
    }
}
