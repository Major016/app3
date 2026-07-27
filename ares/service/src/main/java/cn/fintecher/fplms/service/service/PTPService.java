package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CasePtpCheckRecord;
import cn.fintecher.fplms.entity.domain.QCasePtpCheckRecord;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.PlcCasePtpCheckRecordRepository;
import cn.fintecher.fplms.service.repository.RuleCodeRepository;
import cn.hutool.core.collection.IterUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PTPService {


    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private RuleCodeRepository ruleCodeRepository;

    /**
     * 获取ptp留存天数
     *
     * @param caseNumber
     * @return
     */
    public String getRetainedDays(String caseNumber) {
        CaseInfo caseInfo = Optional.ofNullable(caseInfoRepository.findByCaseNumber(caseNumber)).orElse(new CaseInfo());
        RuleCode ruleCode = Optional.ofNullable(ruleCodeRepository.findFirstByRuleCode(caseInfo.getRuleCode())).orElse(new RuleCode());
        return String.valueOf(Optional.ofNullable(ruleCode.getPtpRetainedDays()).orElse(0));
    }

}
