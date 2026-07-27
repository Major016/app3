package cn.caijiajia.aresplus.application.service.outsource;

import cn.caijiajia.aresplus.dto.resp.outsource.OutsourcingRecordsResponse;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcOutSourceCompanyMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcOutSourceFollowupMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcOutSourceCompany;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcOutSourceFollowup;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcOutSourceFollowupExample;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
public class OutSourceAiFollowupService{

    @Autowired
    PlcOutSourceFollowupMapper plcOutSourceFollowupMapper;

    @Autowired
    PlcOutSourceCompanyMapper plcOutSourceCompanyMapper;

    @Autowired
    PlcCaseInfoMapper plcCaseInfoMapper;
    @Autowired
    ModelMapper modelMapper;

    public OutsourcingRecordsResponse queryOutSourceAiFollowup(Integer currentPage,
                                                                Integer pageSize,
                                                                Date collectionStartAt,
                                                                Date collectionEndAt,
                                                                String custNo,
                                                                String collectionStatus,
                                                                String collectionType,
                                                                String contactsName) {
        OutsourcingRecordsResponse outsourcingRecordsResponse = new OutsourcingRecordsResponse();
        Condition<CaseInfo> condition = new Condition<>(CaseInfo.class);
        condition.and().andEqual(CaseInfo::getCaseNumber, custNo);
        List<CaseInfo> caseInfoList = plcCaseInfoMapper.findAllByCondition(condition);
        if (CollectionUtils.isNotEmpty(caseInfoList)) {
            CaseInfo caseInfo = caseInfoList.get(0);
            PlcOutSourceFollowupExample followupExample = new PlcOutSourceFollowupExample();
            PlcOutSourceFollowupExample.Criteria criteria = followupExample.createCriteria().andUidEqualTo(caseInfo.getUid());
            if (Objects.nonNull(collectionStartAt)) {
                criteria.andFollowupAtGreaterThanOrEqualTo(collectionStartAt);
            }
            if (Objects.nonNull(collectionEndAt)) {
                criteria.andFollowupAtLessThanOrEqualTo(collectionEndAt);
            }
            if (StringUtils.isNotBlank(collectionType)) {
                criteria.andFollowupTypeLike("%" + collectionType + "%");
            }
            if (StringUtils.isNotBlank(collectionStatus)) {
                criteria.andSummaryCodeLike("%" + collectionStatus + "%");
            }
            if (StringUtils.isNotBlank(contactsName)) {
                criteria.andContNameEqualTo(contactsName);
            }
            followupExample.setOrderByClause("followup_at desc, id desc");
            Page<Object> Page = PageHelper.startPage(currentPage, pageSize);
            List<PlcOutSourceFollowup> outSourceFollowups = plcOutSourceFollowupMapper.selectByExample(followupExample);
            List<OutsourcingRecordsResponse.Info> infos = Lists.newArrayList();
            outSourceFollowups.forEach(v -> {
                OutsourcingRecordsResponse.Info info = new OutsourcingRecordsResponse.Info();
                info.setCollectionAt(v.getFollowupAt());
                info.setCollectionType(v.getFollowupType());
                info.setContactsName(v.getContName());
                info.setContactTelation(v.getContactRelation());
                info.setCollectionStatus(v.getSummaryCode());
                info.setRemark(v.getRemark());
                PlcOutSourceCompany plcOutSourceCompany = plcOutSourceCompanyMapper.findbyCompanyCode(v.getCompanyCode());
                info.setSourceName(Objects.nonNull(plcOutSourceCompany) ? plcOutSourceCompany.getCompanyName() : null);
                infos.add(info);
            });
            outsourcingRecordsResponse.setInfoList(infos);
            outsourcingRecordsResponse.setRecordTotalCount(Page.getTotal());
            outsourcingRecordsResponse.setPageSize(Page.getPageSize());
            return outsourcingRecordsResponse;
        }
        return outsourcingRecordsResponse;
    }
}
