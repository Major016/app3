package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.CaseAdjustType;
import cn.fintecher.fplms.entity.domain.QCaseAdjustType;
import cn.fintecher.fplms.entity.domain.UserTag;
import cn.fintecher.fplms.service.model.request.AddAdjustTypeRequest;
import cn.fintecher.fplms.service.model.request.FindAllTypeRequest;
import cn.fintecher.fplms.service.model.request.ModifyAdjustTypeRequest;
import cn.fintecher.fplms.service.model.response.CaseAdjustTypeResponse;
import cn.fintecher.fplms.service.repository.CaseAdjustTypeRepository;
import cn.fintecher.fplms.service.repository.UserTagRepository;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.IterableUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 10:08 上午 2020/11/20
 */

@Service("caseAdjustTypeService")
public class CaseAdjustTypeService {
    @Autowired
    private CaseAdjustTypeRepository caseAdjustTypeRepository;

    @Autowired
    private UserTagRepository userTagRepository;

    @Autowired
    private ModelMapper modelMapper;

    /**
     * 新增案件调整类型
     */
    public void addAdjustType(AddAdjustTypeRequest request, UserModel userModel) {
        QCaseAdjustType qCaseAdjustType = QCaseAdjustType.caseAdjustType;
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(qCaseAdjustType.name.eq(request.getName()));
        Optional<CaseAdjustType> optional = caseAdjustTypeRepository.findOne(builder);
        if (optional.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该调整类型名称已存在");
        }
        //获取标签
        List<UserTag> userTags = new ArrayList<>();
        if (Objects.nonNull(request.getTagIds()) && !request.getTagIds().isEmpty()) {
            userTags = userTagRepository.findAllById(request.getTagIds());
        }
        List<UserTag> delUserTags = new ArrayList<>();
        if (Objects.nonNull(request.getDelTagIds()) && !request.getDelTagIds().isEmpty()) {
            delUserTags = userTagRepository.findAllById(request.getDelTagIds());
        }
        CaseAdjustType caseAdjustType = new CaseAdjustType();
        //调整类型名称
        caseAdjustType.setName(request.getName());
        //默认审核通过
        caseAdjustType.setApplyStatus(ApplyStatus.PASS);
        caseAdjustType.setStatus(request.getStatus());
        //标签集合
        caseAdjustType.setUserTags(new HashSet<>(userTags));
        //释放标签集合
        caseAdjustType.setDelTags(new HashSet<>(delUserTags));
        //注记
        caseAdjustType.setNote(request.getNote());
        //经办人ID
        caseAdjustType.setAgentId(userModel.getUserId());
        //经办人代号
        caseAdjustType.setAgentCode(userModel.getHandCode());
        //经办人姓名
        caseAdjustType.setAgentName(userModel.getRealName());
        //维护时间
        caseAdjustType.setMaintainDate(ZwDateUtil.getNowDateTime());
        //创建时间
        caseAdjustType.setCreatedAt(ZwDateUtil.getNowDateTime());
        caseAdjustType.setUpdatedAt(ZwDateUtil.getNowDateTime());
        caseAdjustType.setTenantCode(userModel.getSelectTenantCode());
        caseAdjustTypeRepository.save(caseAdjustType);

    }

    /**
     * 修改案件调整类型
     */
    public void modifyAdjustType(ModifyAdjustTypeRequest request, UserModel userModel) {
        QCaseAdjustType qCaseAdjustType = QCaseAdjustType.caseAdjustType;
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(qCaseAdjustType.name.eq(request.getName()).and(qCaseAdjustType.id.ne(request.getId())));
        Optional<CaseAdjustType> optional = caseAdjustTypeRepository.findOne(builder);
        if (optional.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该调整类型名称已存在");
        }
        Optional<CaseAdjustType> caseAdjustTypeOptional = caseAdjustTypeRepository.findById(request.getId());
        if (!caseAdjustTypeOptional.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该调整类型不存在");
        }
        //获取标签
        List<UserTag> userTags = new ArrayList<>();
        if (Objects.nonNull(request.getTagIds()) && !request.getTagIds().isEmpty()) {
            userTags = userTagRepository.findAllById(request.getTagIds());
        }
        List<UserTag> delTags = new ArrayList<>();
        if (Objects.nonNull(request.getDelTagIds()) && !request.getDelTagIds().isEmpty()) {
            delTags = userTagRepository.findAllById(request.getDelTagIds());
        }
        CaseAdjustType caseAdjustType = caseAdjustTypeOptional.get();
        //标签集合
        caseAdjustType.setUserTags(new HashSet<>(userTags));
        //释放标签集合
        caseAdjustType.setDelTags(new HashSet<>(delTags));
        MyBeanUtils.copyProperties(request, caseAdjustType);
        caseAdjustType.setMaintainDate(ZwDateUtil.getNowDateTime());
        //经办人ID
        caseAdjustType.setAgentId(userModel.getUserId());
        //经办人代号
        caseAdjustType.setAgentCode(userModel.getHandCode());
        //经办人姓名
        caseAdjustType.setAgentName(userModel.getRealName());
        caseAdjustType.setUpdatedAt(ZwDateUtil.getNowDateTime());
        caseAdjustType.setTenantCode(userModel.getSelectTenantCode());
        caseAdjustTypeRepository.save(caseAdjustType);

    }

    /**
     * 分页查询案件调整类型
     */
    public Page<CaseAdjustTypeResponse> findAllTypes(FindAllTypeRequest request, Pageable pageable) {
        BooleanBuilder builder = request.getBuilder();
        PageRequest pageRequest = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), new Sort(Sort.Direction.DESC, "createdAt"));
        Page<CaseAdjustType> result = caseAdjustTypeRepository.findAll(builder, pageRequest);
        Page<CaseAdjustTypeResponse> page = result.map(e -> modelMapper.map(e, CaseAdjustTypeResponse.class));
        page.getContent().forEach(e -> {
            Set<UserTag> set = e.getUserTags();
            if (!set.isEmpty()) {
                for (UserTag userTag : set) {
                    e.getAt().add(userTag.getDescription());
                }
            }
            Set<UserTag> delSet = e.getDelTags();
            if (!delSet.isEmpty()) {
                for (UserTag userTag : delSet) {
                    e.getDelAt().add(userTag.getDescription());
                }
            }
        });
        return page;
    }

    /**
     * 查询所有生效的案件调整类型
     */
    public List<CaseAdjustTypeResponse> getEffectTypes(UserModel userModel) {
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(QCaseAdjustType.caseAdjustType.status.eq(CommonState.ENABLED).
                and(QCaseAdjustType.caseAdjustType.tenantCode.eq(userModel.getSelectTenantCode())));
        Iterable<CaseAdjustType> iterable = caseAdjustTypeRepository.findAll(builder);
        List<CaseAdjustType> list = IterableUtils.toList(iterable);

        List<CaseAdjustType> resultList = new ArrayList<>();
        Date date = new Date();
        for (CaseAdjustType response : list) {
            AtomicBoolean flag = new AtomicBoolean(false);
            response.getUserTags().forEach(set -> {
                if (set.getProperty().equals(CommonFlag.YES)) {
                    Date expirationDate = set.getExpirationDate();
                    if (expirationDate == null || expirationDate.after(date)) {
                        flag.set(true);
                    }
                }
            });

            if (flag.get()) {
                resultList.add(response);
            }
        }

        Type listType = new TypeToken<List<CaseAdjustTypeResponse>>() {
        }.getType();
        return modelMapper.map(resultList, listType);
    }

}
