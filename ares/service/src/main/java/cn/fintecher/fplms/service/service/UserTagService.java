package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.response.TagResponse;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.model.request.AddUserTagRequest;
import cn.fintecher.fplms.service.model.request.FindAllTagsRequest;
import cn.fintecher.fplms.service.model.request.ModifyUserTagRequest;
import cn.fintecher.fplms.service.model.request.UpdateStatusRequest;
import cn.fintecher.fplms.service.repository.CaseAdjustTypeRepository;
import cn.fintecher.fplms.service.repository.CaseApplyRecordHistoryRepository;
import cn.fintecher.fplms.service.repository.UserTagApplyRepository;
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
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Type;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 9:23 上午 2020/11/18
 */

@Service("userTagService")
@Transactional(rollbackFor = Exception.class)
public class UserTagService {
    @Autowired
    private UserTagRepository userTagRepository;

    @Autowired
    private UserTagApplyRepository userTagApplyRepository;

    @Autowired
    private CaseAdjustTypeRepository caseAdjustTypeRepository;

    @Autowired
    private ModelMapper modelMapper;

    private static final SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_TIME_PATTERN);

    /**
     * 新增标签
     */
    public void addTag(AddUserTagRequest request, UserModel userModel) {
        UserTag userTag = new UserTag();
        QUserTag qUserTag = QUserTag.userTag;
        Optional<UserTag> optional = userTagRepository.findOne(qUserTag.code.eq(request.getCode()).and(qUserTag.isSystem.eq(CommonFlag.YES)));
        if (optional.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该代码编号已存在");
        }
        Optional<UserTag> optional2 = userTagRepository.findOne(qUserTag.description.eq(request.getDescription()).and(qUserTag.isSystem.eq(CommonFlag.YES)));
        if (optional2.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该标签描述已存在");
        }
        MyBeanUtils.copyPropertiesIgnoreNull(request, userTag);
        if (request.getExpirationDate() != null) {
            try {
                userTag.setExpirationDate(sdf.parse(sdf.format(ZwDateUtil.getEndOfDay(request.getExpirationDate()))));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        //是否系统标签 是
        userTag.setIsSystem(CommonFlag.YES);
        //默认状态启用
        userTag.setTagStatus(CommonState.ENABLED);
        //经办人ID
        userTag.setAgentId(userModel.getUserId());
        //经办代号
        userTag.setAgentCode(userModel.getUserCode());
        //经办人姓名
        userTag.setAgentName(userModel.getRealName());
        userTag.setTagLevel(TagLevel.AT);
        //经办时间
        userTag.setMaintainDate(ZwDateUtil.getNowDateTime());
        //创建时间
        userTag.setCreatedAt(ZwDateUtil.getNowDateTime());
        userTag.setUpdatedAt(ZwDateUtil.getNowDateTime());
        userTag.setTenantCode(userModel.getSelectTenantCode());
        userTagRepository.save(userTag);

    }

    /**
     * 修改标签状态
     */
    public void updateStatus(UpdateStatusRequest request, UserModel userModel) {
        Optional<UserTag> optional = userTagRepository.findById(request.getId());
        if (!optional.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该标签不存在");
        }
        UserTag userTag = optional.get();
        //标签状态
        userTag.setTagStatus(request.getStatus());
        //是否系统标签 是
        userTag.setIsSystem(CommonFlag.YES);
        //复核人ID
        userTag.setReviewerId(userModel.getUserId());
        //复核人代号
        userTag.setReviewerCode(userModel.getUserCode());
        //复核人姓名
        userTag.setReviewerName(userModel.getRealName());
        //复核时间
        userTag.setReviewerDate(ZwDateUtil.getNowDateTime());
        //修改时间
        userTag.setUpdatedAt(ZwDateUtil.getNowDateTime());
        userTagRepository.save(userTag);

        //修改案件类型
        if (Objects.equals(request.getStatus().toString(), TagStatus.STOP_USE.toString())) {
            //停用
            Iterable<CaseAdjustType> iterable = caseAdjustTypeRepository.findAll(QCaseAdjustType.caseAdjustType.userTags.any().id.eq(userTag.getId()));
            List<CaseAdjustType> list = IterableUtils.toList(iterable);
//            list.addAll(IterableUtils.toList(iterable));
            list.forEach(e -> {
                e.getUserTags().remove(userTag);
                e.setUpdatedAt(ZwDateUtil.getNowDateTime());
            });
            caseAdjustTypeRepository.saveAll(list);
        }
    }

    /**
     * 分页查询标签
     */
    public Page<UserTag> findAllTags(FindAllTagsRequest request, Pageable pageable) {
        BooleanBuilder builder = request.getBuilder();
        PageRequest page = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.Direction.DESC, "maintainDate");
        return userTagRepository.findAll(builder, page);
    }

    /**
     * 修改标签
     */
    public void modifyTag(ModifyUserTagRequest request, UserModel userModel) {
        Optional<UserTag> optional = userTagRepository.findById(request.getId());
        if (!optional.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该标签不存在");
        }
        boolean codeExists = userTagRepository.exists(QUserTag.userTag.code.eq(request.getCode())
                .and(QUserTag.userTag.isSystem.eq(CommonFlag.YES))
                .and(QUserTag.userTag.id.ne(request.getId())));
        if (codeExists){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "标签代码已存在");
        }
        boolean descexists = userTagRepository.exists(QUserTag.userTag.description.eq(request.getDescription())
                .and(QUserTag.userTag.isSystem.eq(CommonFlag.YES))
                .and(QUserTag.userTag.id.ne(request.getId())));
        if (descexists){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "标签名称已存在");
        }
        UserTag userTag = optional.get();
        MyBeanUtils.copyProperties(request, userTag);
        userTag.setUpdatedAt(ZwDateUtil.getNowDateTime());
        userTag.setMaintainDate(ZwDateUtil.getNowDateTime());
        //经办人ID
        userTag.setAgentId(userModel.getUserId());
        //经办代号
        userTag.setAgentCode(userModel.getUserCode());
        //经办人姓名
        userTag.setAgentName(userModel.getRealName());
        userTag.setTenantCode(userModel.getSelectTenantCode());//渠道编码
        userTagRepository.save(userTag);
    }

    /**
     * 查询所有生效标签
     */
    public List<TagResponse> getEffectTags(TagLevel tagLevel,UserModel userModel) {
        QUserTag qUserTag = QUserTag.userTag;
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(qUserTag.isSystem.eq(CommonFlag.YES));
        builder.and(qUserTag.expirationDate.isNull().or(qUserTag.expirationDate.goe(new Date())));
        builder.and(qUserTag.tagSource.eq(TagSourceCategory.SYSTEM));
        builder.and(qUserTag.tenantCode.eq(userModel.getSelectTenantCode()));
//        builder.and(qUserTag.tenantCode.eq(this.tenantCode));
        if (Objects.nonNull(tagLevel)) {
            builder.and(qUserTag.tagLevel.eq(tagLevel));
        }
        Iterable<UserTag> iterable = userTagRepository.findAll(builder);
        Iterator<UserTag> iterator = iterable.iterator();
        Date date = new Date();
        while (iterator.hasNext()) {
            UserTag tag = iterator.next();
            if (tag.getTagStatus().equals(CommonState.DISABLED)) {
                // 标签停用
                iterator.remove();
            }
            Date expirationDate = tag.getExpirationDate();
            if (expirationDate != null && expirationDate.before(date)) {
                // 标签过期
                iterator.remove();
            }
        }
        List<UserTag> list = IterableUtils.toList(iterable);
        Type listType = new TypeToken<List<TagResponse>>() {
        }.getType();
        return modelMapper.map(list, listType);
    }

    /**
     * 根据ID获取标签申请信息
     */
    public UserTagApply getTagApplyById(Long applyId) {
        Optional<UserTagApply> optional = userTagApplyRepository.findById(applyId);
        if (optional.isPresent()) {
            return optional.get();
        } else {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该标签审批不存在");
        }
    }

    /**
     * 根据tagId获取标签申请信息列表
     *
     * @param id
     * @return
     */
    public Page<UserTagApply> getTagApplyByTagId(Long id, Pageable pageable) {
        PageRequest page = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), new Sort(Sort.Direction.DESC, "createdAt"));
        return userTagApplyRepository.findAll(QUserTagApply.userTagApply.tagId.eq(id)
                .and(QUserTagApply.userTagApply.applyStatus.eq(ApplyStatus.PASS)), page);
    }

}
