package cn.fintecher.fplms.service.config;

import cn.fintecher.fplms.common.model.response.DebtCaseInfoResponse;
import cn.fintecher.fplms.common.model.response.PersonalInfoResponse;
import cn.fintecher.fplms.common.model.strategy.StrategyCaseData;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.Role;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.entity.report.TagReport;
import cn.fintecher.fplms.service.model.ManualCaseData;
import cn.fintecher.fplms.service.model.RoleModel;
import cn.fintecher.fplms.service.model.TagReportModel;
import cn.fintecher.fplms.service.model.TurnRecordReportModel;
import cn.fintecher.fplms.service.model.response.*;
import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/**
 * @author
 */
@Configuration
public class ModelMapperAresConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.getConfiguration().setAmbiguityIgnored(true);
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        modelMapper.addMappings(new PropertyMap<Personal, PersonalInfoResponse>() {
            @Override
            protected void configure() {map().setMobileNo(source.getMobileNo());}
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, TelPersonalCasePoolResponse>() {
            @Override
            protected void configure() {
                map().setCaseNumber(source.getCaseInfo().getCaseNumber());
                map().setCustomerName(source.getCaseInfo().getCustomerName());
                map().setUid(source.getCaseInfo().getUid());
                map().setTotalUnpaidAmount(source.getCaseInfo().getTotalUnpaidAmount());
                map().setTodayMoney(source.getCaseInfo().getTodayMoney());
                map().setRuleName(source.getCaseInfo().getRuleName());
                map().setOverdueDays(source.getCaseInfo().getOverdueDays());
                map().setOverdueStatus(source.getCaseInfo().getOverdueStatus());
                map().setTotalOverdueAmount(source.getCaseInfo().getTotalOverdueAmount());
                map().setFollowupStatus(source.getCaseInfo().getFollowupStatus());
                map().setLatelyFollowupTime(source.getCaseInfo().getLatelyFollowupTime());
                map().setPhoneCode(source.getCaseInfo().getPhoneCode());
            }
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, TelTeamCasePoolResponse>() {
            @Override
            protected void configure() {
                map().setCaseNumber(source.getCaseInfo().getCaseNumber());
                map().setCustomerName(source.getCaseInfo().getCustomerName());
                map().setUid(source.getCaseInfo().getUid());
                map().setTotalUnpaidAmount(source.getCaseInfo().getTotalUnpaidAmount());
                map().setTodayMoney(source.getCaseInfo().getTodayMoney());
                map().setRuleName(source.getCaseInfo().getRuleName());
                map().setOverdueDays(source.getCaseInfo().getOverdueDays());
                map().setOverdueStatus(source.getCaseInfo().getOverdueStatus());
                map().setTotalOverdueAmount(source.getCaseInfo().getTotalOverdueAmount());
                map().setFollowupStatus(source.getCaseInfo().getFollowupStatus());
                map().setLatelyFollowupTime(source.getCaseInfo().getLatelyFollowupTime());
                map().setPhoneCode(source.getCaseInfo().getPhoneCode());
            }
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, TelReturncPoolResponse>() {
            @Override
            protected void configure() {}
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, VisitWaitDistributionResponse>() {
            @Override
            protected void configure() {}
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, VisitPersonalCasePoolResponse>() {
            @Override
            protected void configure() {map().setDistributeTime(source.getDistributeTime());}
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, VisitTeamCasePoolResponse>() {
            @Override
            protected void configure() {map().setDistributeTime(source.getDistributeTime());}
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, VisitReturncPoolResponse>() {
            @Override
            protected void configure() {map().setDistributeTime(source.getDistributeTime());}
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, VisitSettleCasePoolResponse>() {
            @Override
            protected void configure() {map().setDistributeTime(source.getDistributeTime());}
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, VisitPauseCasePoolResponse>() {
            @Override
            protected void configure() {map().setDistributeTime(source.getDistributeTime());}
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, VisitRecoverCasePoolResponse>() {
            @Override
            protected void configure() {}
        });
        setMapperFirst(modelMapper);
        setMapperSub(modelMapper);
        setMapper(modelMapper);
        return modelMapper;
    }

    private void setMapperFirst(ModelMapper modelMapper) {
        modelMapper.getConfiguration().setFullTypeMatchingRequired(true);
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, ManualCaseData>() {
            @Override
            protected void configure() {map().setId(source.getId());}
        });
        modelMapper.addMappings(new PropertyMap<CaseAssist, ManualCaseData>() {
            @Override
            protected void configure() {
                map().setId(source.getId());
                map().setAmt(source.getOverdueAmount());
                map().setCapital(source.getOverdueCapital());
                map().setOverdueCapital(source.getOverdueCapital());
            }
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, TelSettleCasePoolResponse>() {
            @Override
            protected void configure() {}
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, RobCaseResponse>() {
            @Override
            protected void configure() {
                map().setDeptId(source.getDeptId());
                map().setCurrentCollectorRealName(source.getCurrentCollectorRealName());
            }
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, StrategyCaseData>() {
            @Override
            protected void configure() {
                map().setId(source.getId());
                map().setCaseId(source.getCaseInfo().getId());
                map().setCurrentCollectorId(source.getCurrentCollectorId());
                map().setOverdueDays(source.getCaseInfo().getOverdueDays());
                map().setBatchNumber(source.getCaseInfo().getBatchNumber());
            }
        });
        modelMapper.addMappings(new PropertyMap<CaseInfo, StrategyCaseData>() {
            @Override
            protected void configure() {
                map().setId(source.getId());
                map().setOverdueDays(source.getOverdueDays());
                map().setBatchNumber(source.getBatchNumber());
            }
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, DebtCaseInfoResponse>() {
            @Override
            protected void configure() {
                map().setId(source.getId());
                map().setCaseNumber(source.getCaseInfo().getCaseNumber());
                map().setOverdueDays(source.getCaseInfo().getOverdueDays());
            }
        });
        modelMapper.addMappings(new PropertyMap<StrategyCaseData, ManualCaseData>() {
            @Override
            protected void configure() {
                map().setId(source.getId());
                map().setAmt(source.getOverdueAmount());
                map().setCapital(BigDecimal.ZERO);
                map().setOutAmount(BigDecimal.ZERO);
                map().setOverdueCapital(BigDecimal.ZERO);
            }
        });
    }

    private void setMapperSub(ModelMapper modelMapper) {
        modelMapper.addMappings(new PropertyMap<CaseAssist, CaseAssistResponse>() {
            @Override
            protected void configure() {
                map().setCaseId(source.getCaseInfoRecord().getCaseInfo().getId());
                map().setCaseNumber(source.getCaseInfoRecord().getCaseInfo().getCaseNumber());
                map().setBatchNumber(source.getCaseInfoRecord().getCaseInfo().getBatchNumber());
                map().setOverdueDays(source.getCaseInfoRecord().getCaseInfo().getOverdueDays());
                map().setCurrentCollectorRealName(source.getCaseInfoRecord().getCurrentCollectorRealName());
            }
        });
        modelMapper.addMappings(new PropertyMap<CaseAssist, LitigationResponse>() {
            @Override
            protected void configure() {
                map().setCaseId(source.getCaseInfoRecord().getCaseInfo().getId());
                map().setCaseNumber(source.getCaseInfoRecord().getCaseInfo().getCaseNumber());
            }
        });
        modelMapper.addMappings(new PropertyMap<CaseAssist, SynergisticDistributionResponse>() {
            @Override
            protected void configure() {
                map().setCaseId(source.getCaseInfoRecord().getCaseInfo().getId());
                map().setCaseNumber(source.getCaseInfoRecord().getCaseInfo().getCaseNumber());
                map().setCurrentCollectorRealName(source.getCurrentCollectorName());
            }
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, SmartCollectionResponse>() {
            @Override
            protected void configure() {map().setCurrentCollector(source.getCurrentCollectorRealName());}
        });
        modelMapper.addMappings(new PropertyMap<CaseInfo, CaseWaitDistributeResponse>() {
            @Override
            protected void configure() {map().setBatchNumber(source.getBatchNumber());}
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, LegalWaitDistributionResponse>() {
            @Override
            protected void configure() {}
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, LegalPersonalCasePoolResponse>() {
            @Override
            protected void configure() {}
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, LegalTeamCasePoolResponse>() {
            @Override
            protected void configure() {}
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, LegalReturncPoolResponse>() {
            @Override
            protected void configure() {
                map().setDistributeTime(source.getDistributeTime());

            }
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, LegalSettleCasePoolResponse>() {
            @Override
            protected void configure() {}
        });
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, LegalRecoverCasePoolResponse>() {
            @Override
            protected void configure() {}
        });
    }

    private void setMapper(ModelMapper modelMapper) {
        // 业务查询-案件流转查询
        modelMapper.addMappings(new PropertyMap<TurnRecord, AllTurnRecordResponse>() {
            @Override
            protected void configure() {
                map().setBatchNumber(source.getCaseInfo().getBatchNumber());
                map().setCaseId(source.getCaseInfo().getId());
            }
        });
        // 业务查询-案件查询
        modelMapper.addMappings(new PropertyMap<CaseInfo, CaseInfoResponse>() {
            @Override
            protected void configure() {
            }
        });
        // 业务查询-短信发送查询
        modelMapper.addMappings(new PropertyMap<MessageSendRecord, MessageSendRecordResponse>() {
            @Override
            protected void configure() {
                map().setCaseId(source.getCaseInfo().getId());
                map().setBatchNumber(source.getCaseInfo().getBatchNumber());
            }
        });
        //案件调整类型
        modelMapper.addMappings(new PropertyMap<CaseAdjustType, CaseAdjustTypeResponse>() {
            @Override
            protected void configure() {
                map().setUserTags(source.getUserTags());
                map().setDelTags(source.getDelTags());
                map().setStatus(source.getStatus());
            }
        });
        //客户标签
        modelMapper.addMappings(new PropertyMap<Personal, AllTagResponse>() {
            @Override
            protected void configure() {
                map().setCaseNumber(null);
                map().setProductType(null);
                map().setPersonalId(source.getPersonalNo());
                map().setPersonalName(source.getPersonalName());
                map().setUserTags(source.getUserTags());
            }
        });
        //账户标签
        modelMapper.addMappings(new PropertyMap<CaseInfo, AllTagResponse>() {
            @Override
            protected void configure() {
                map().setCaseNumber(source.getCaseNumber());
            }
        });
        //关联订单
        modelMapper.addMappings(new PropertyMap<LoanInfo, LoanInfoResponse>() {
            @Override
            protected void configure() {
                map().setFundChannel(source.getFundChannel());
            }
        });
        modelMapper.addMappings(new PropertyMap<Department, SubDepartmentResponse>() {
            @Override
            protected void configure() {
                map().setParentId(source.getParent().getId());
            }
        });
        modelMapper.addMappings(new PropertyMap<User, UserResponse>() {
            @Override
            protected void configure() {
                map().setRoleName(null);
                map().setDeptId(source.getDepartment().getId());
                map().setDeptCode(source.getDepartment().getDeptCode());
                map().setCreateTime(source.getCreatedAt());
            }
        });
        modelMapper.addMappings(new PropertyMap<Role, RoleModel>() {
            @Override
            protected void configure() {
                map().setCreateTime(source.getTimeCreated());
            }
        });
        //标签
        modelMapper.addMappings(new PropertyMap<TagReport, TagReportModel>() {
            @Override
            protected void configure() {
                map().setTagName(source.getDescription());
            }
        });

        modelMapper.addMappings(new PropertyMap<CaseInfo, QueueCasesResponse>() {
            @Override
            protected void configure() {
            }
        });
        //流转报表
        modelMapper.addMappings(new PropertyMap<CaseTurnRecord, TurnRecordReportModel>() {
            @Override
            protected void configure() {
            }
        });
        //委外团队案件池
        modelMapper.addMappings(new PropertyMap<CaseInfoRecord, OutSourceCasePoolResponse>() {
            @Override
            protected void configure() {
                map().setCaseNumber(source.getCaseInfo().getCaseNumber());
                map().setCustomerName(source.getCaseInfo().getCustomerName());
                map().setUid(source.getCaseInfo().getUid());
                map().setTotalUnpaidAmount(source.getCaseInfo().getTotalUnpaidAmount());
                map().setRuleName(source.getCaseInfo().getRuleName());
                map().setOverdueDays(source.getCaseInfo().getOverdueDays());
                map().setOverdueStatus(source.getCaseInfo().getOverdueStatus());
                map().setTotalOverdueAmount(source.getCaseInfo().getTotalOverdueAmount());
                map().setAllocatedStatus(source.getCaseInfo().getAllocatedStatus());
                map().setUpdatedAt(source.getCaseInfo().getUpdatedAt());
                map().setOutsourceName(source.getCaseInfo().getOutsourceName());
                map().setEntrustEndDate(source.getCaseInfo().getEntrustEndDate());
                map().setEntrustStartDate(source.getCaseInfo().getEntrustDate());
                map().setApiChannelList(source.getCaseInfo().getApiChannelList());
                map().setApiCustomer(source.getCaseInfo().getApiCustomer());
                map().setTodayMoney(source.getCaseInfo().getTodayMoney());
            }
        });
        //审批查询
        modelMapper.addMappings(new PropertyMap<CaseApplyRecord, CaseApplyRecordResponse>() {
            @Override
            protected void configure() {
//                map().setCaseNumber(source.getCaseInfo().getCaseNumber());
            }
        });
    }

}
