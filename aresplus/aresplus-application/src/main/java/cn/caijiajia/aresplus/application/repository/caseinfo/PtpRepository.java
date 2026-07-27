package cn.caijiajia.aresplus.application.repository.caseinfo;

import cn.caijiajia.aresplus.infrastructure.mapper.PtpCheckRecordMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.CasePtpCheckRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


@Slf4j
@Repository
public class PtpRepository {

    @Resource
    private PtpCheckRecordMapper ptpCheckRecordMapper;

    @Resource
    private ModelMapper modelMapper;

    /**
     * 根据是否承诺还款留案案件获取案件号
     * @return
     */
    public List<String> listRetainedCaseNumber(){
        Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());

        Condition<CasePtpCheckRecord> condition = new Condition<>(CasePtpCheckRecord.class);
        condition.and()
                .andGreaterThanEqual(CasePtpCheckRecord::getCheckAt, currentDate);
        List<CasePtpCheckRecord> casePtpCheckRecords = ptpCheckRecordMapper.findAllByCondition(condition);

        if(CollectionUtils.isEmpty(casePtpCheckRecords)) return Lists.newArrayList();
        return casePtpCheckRecords.stream().map(CasePtpCheckRecord::getCaseNumber).collect(Collectors.toList());
    }

    public List<CasePtpCheckRecord> findByCaseNumberIn(List<String> caseNumbers) {
        Condition<CasePtpCheckRecord> condition = new Condition<>(CasePtpCheckRecord.class);
        condition.and().andIn(CasePtpCheckRecord::getCaseNumber, caseNumbers);
        return ptpCheckRecordMapper.findAllByCondition(condition);
    }
}
