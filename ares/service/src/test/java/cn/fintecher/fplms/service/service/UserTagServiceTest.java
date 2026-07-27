package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.response.TagResponse;
import cn.fintecher.fplms.entity.domain.CaseAdjustType;
import cn.fintecher.fplms.entity.domain.UserTag;
import cn.fintecher.fplms.entity.domain.UserTagApply;
import cn.fintecher.fplms.service.model.request.AddUserTagRequest;
import cn.fintecher.fplms.service.model.request.FindAllTagsRequest;
import cn.fintecher.fplms.service.model.request.ModifyUserTagRequest;
import cn.fintecher.fplms.service.model.request.UpdateStatusRequest;
import cn.fintecher.fplms.service.repository.CaseAdjustTypeRepository;
import cn.fintecher.fplms.service.repository.UserTagApplyRepository;
import cn.fintecher.fplms.service.repository.UserTagRepository;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.*;

import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class UserTagServiceTest {

    @Mock
    private UserTagRepository mockUserTagRepository;
    @Mock
    private UserTagApplyRepository mockUserTagApplyRepository;
    @Mock
    private CaseAdjustTypeRepository mockCaseAdjustTypeRepository;
    @Mock
    private ModelMapper mockModelMapper;

    @InjectMocks
    private UserTagService userTagServiceUnderTest;



    @Test
    public void testAddTag_UserTagRepositoryFindOneReturnsAbsent() {
        // Setup
        final AddUserTagRequest request = new AddUserTagRequest();
        request.setCode("code");
        request.setTagStatus(CommonState.ENABLED);
        request.setDescription("description");
        request.setProperty(CommonFlag.YES);
        request.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .userCode("userCode")
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockUserTagRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        userTagServiceUnderTest.addTag(request, userModel);


    }

    @Test
    public void testUpdateStatus() {
        // Setup
        final UpdateStatusRequest request = new UpdateStatusRequest();
        request.setId(0L);
        request.setStatus(CommonState.ENABLED);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .userCode("userCode")
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure UserTagRepository.findById(...).
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setTagStatus(CommonState.ENABLED);
        userTag1.setTagLevel(TagLevel.AT);
        userTag1.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setIsSystem(CommonFlag.YES);
        userTag1.setAgentId(0L);
        userTag1.setAgentCode("userCode");
        userTag1.setAgentName("realName");
        userTag1.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setReviewerId(0L);
        userTag1.setReviewerCode("userCode");
        userTag1.setReviewerName("realName");
        userTag1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setTenantCode("selectTenantCode");
        final Optional<UserTag> userTag = Optional.of(userTag1);
        when(mockUserTagRepository.findById(0L)).thenReturn(userTag);

        // Configure CaseAdjustTypeRepository.findAll(...).
        final CaseAdjustType caseAdjustType = new CaseAdjustType();
        final UserTag userTag2 = new UserTag();
        userTag2.setId(0L);
        userTag2.setTagStatus(CommonState.ENABLED);
        userTag2.setTagLevel(TagLevel.AT);
        userTag2.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setIsSystem(CommonFlag.YES);
        userTag2.setAgentId(0L);
        userTag2.setAgentCode("userCode");
        userTag2.setAgentName("realName");
        userTag2.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setReviewerId(0L);
        userTag2.setReviewerCode("userCode");
        userTag2.setReviewerName("realName");
        userTag2.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setTenantCode("selectTenantCode");
        caseAdjustType.setUserTags(new HashSet<>(Arrays.asList(userTag2)));
        caseAdjustType.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseAdjustType> caseAdjustTypes = Arrays.asList(caseAdjustType);
//        when(mockCaseAdjustTypeRepository.findAll(any(Predicate.class))).thenReturn(caseAdjustTypes);

        // Run the test
        userTagServiceUnderTest.updateStatus(request, userModel);


    }


    @Test
    public void testUpdateStatus_CaseAdjustTypeRepositoryFindAllReturnsNoItems() {
        // Setup
        final UpdateStatusRequest request = new UpdateStatusRequest();
        request.setId(0L);
        request.setStatus(CommonState.ENABLED);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .userCode("userCode")
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure UserTagRepository.findById(...).
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setTagStatus(CommonState.ENABLED);
        userTag1.setTagLevel(TagLevel.AT);
        userTag1.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setIsSystem(CommonFlag.YES);
        userTag1.setAgentId(0L);
        userTag1.setAgentCode("userCode");
        userTag1.setAgentName("realName");
        userTag1.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setReviewerId(0L);
        userTag1.setReviewerCode("userCode");
        userTag1.setReviewerName("realName");
        userTag1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setTenantCode("selectTenantCode");
        final Optional<UserTag> userTag = Optional.of(userTag1);
        when(mockUserTagRepository.findById(0L)).thenReturn(userTag);

//        when(mockCaseAdjustTypeRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        userTagServiceUnderTest.updateStatus(request, userModel);


    }

    @Test
    public void testFindAllTags() {
        // Setup
        final FindAllTagsRequest request = new FindAllTagsRequest();
        request.setCode("code");
        request.setTagStatus(CommonState.ENABLED);
        request.setPriority(0);
        request.setSystemGroup(SystemGroup.MANUAL);
        request.setProperty(CommonFlag.YES);

        // Configure UserTagRepository.findAll(...).
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setTagStatus(CommonState.ENABLED);
        userTag.setTagLevel(TagLevel.AT);
        userTag.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setIsSystem(CommonFlag.YES);
        userTag.setAgentId(0L);
        userTag.setAgentCode("userCode");
        userTag.setAgentName("realName");
        userTag.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setReviewerId(0L);
        userTag.setReviewerCode("userCode");
        userTag.setReviewerName("realName");
        userTag.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setTenantCode("selectTenantCode");
        final Page<UserTag> userTags = new PageImpl<>(Arrays.asList(userTag));
//        when(mockUserTagRepository.findAll(new BooleanBuilder(null), PageRequest.of(0, 1))).thenReturn(userTags);

        // Run the test
        final Page<UserTag> result = userTagServiceUnderTest.findAllTags(request, PageRequest.of(0, 1));

    }

    @Test
    public void testFindAllTags_UserTagRepositoryReturnsNoItems() {
        // Setup
        final FindAllTagsRequest request = new FindAllTagsRequest();
        request.setCode("code");
        request.setTagStatus(CommonState.ENABLED);
        request.setPriority(0);
        request.setSystemGroup(SystemGroup.MANUAL);
        request.setProperty(CommonFlag.YES);

//        when(mockUserTagRepository.findAll(new BooleanBuilder(null), PageRequest.of(0, 1)))
//                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Run the test
        final Page<UserTag> result = userTagServiceUnderTest.findAllTags(request, PageRequest.of(0, 1));

    }

    @Test
    public void testModifyTag() {
        // Setup
        final ModifyUserTagRequest request = new ModifyUserTagRequest();
        request.setId(0L);
        request.setCode("code");
        request.setDescription("description");
        request.setTagStatus(CommonState.ENABLED);
        request.setProperty(CommonFlag.YES);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .userCode("userCode")
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure UserTagRepository.findById(...).
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setTagStatus(CommonState.ENABLED);
        userTag1.setTagLevel(TagLevel.AT);
        userTag1.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setIsSystem(CommonFlag.YES);
        userTag1.setAgentId(0L);
        userTag1.setAgentCode("userCode");
        userTag1.setAgentName("realName");
        userTag1.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setReviewerId(0L);
        userTag1.setReviewerCode("userCode");
        userTag1.setReviewerName("realName");
        userTag1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setTenantCode("selectTenantCode");
        final Optional<UserTag> userTag = Optional.of(userTag1);
        when(mockUserTagRepository.findById(0L)).thenReturn(userTag);

        when(mockUserTagRepository.exists(any(Predicate.class))).thenReturn(false);

        // Run the test
        userTagServiceUnderTest.modifyTag(request, userModel);


    }

    @Test(expected = CjjClientException.class)
    public void testModifyTag_UserTagRepositoryFindByIdReturnsAbsent() {
        // Setup
        final ModifyUserTagRequest request = new ModifyUserTagRequest();
        request.setId(0L);
        request.setCode("code");
        request.setDescription("description");
        request.setTagStatus(CommonState.ENABLED);
        request.setProperty(CommonFlag.YES);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .userCode("userCode")
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockUserTagRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        userTagServiceUnderTest.modifyTag(request, userModel);
    }

    @Test(expected = CjjClientException.class)
    public void testModifyTag_UserTagRepositoryExistsReturnsTrue() {
        // Setup
        final ModifyUserTagRequest request = new ModifyUserTagRequest();
        request.setId(0L);
        request.setCode("code");
        request.setDescription("description");
        request.setTagStatus(CommonState.ENABLED);
        request.setProperty(CommonFlag.YES);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .userCode("userCode")
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure UserTagRepository.findById(...).
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setTagStatus(CommonState.ENABLED);
        userTag1.setTagLevel(TagLevel.AT);
        userTag1.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setIsSystem(CommonFlag.YES);
        userTag1.setAgentId(0L);
        userTag1.setAgentCode("userCode");
        userTag1.setAgentName("realName");
        userTag1.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setReviewerId(0L);
        userTag1.setReviewerCode("userCode");
        userTag1.setReviewerName("realName");
        userTag1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setTenantCode("selectTenantCode");
        final Optional<UserTag> userTag = Optional.of(userTag1);
        when(mockUserTagRepository.findById(0L)).thenReturn(userTag);

        when(mockUserTagRepository.exists(any(Predicate.class))).thenReturn(true);

        // Run the test
        userTagServiceUnderTest.modifyTag(request, userModel);
    }

    @Test
    public void testGetEffectTags() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .userCode("userCode")
                .selectTenantCode("selectTenantCode")
                .build();
        final TagResponse tagResponse = new TagResponse();
        tagResponse.setId(0L);
        tagResponse.setCode("code");
        tagResponse.setTagStatus(TagStatus.BE_EFFECT);
        tagResponse.setPriority(0);
        tagResponse.setDescription("description");
        final List<TagResponse> expectedResult = Arrays.asList(tagResponse);

        // Configure UserTagRepository.findAll(...).
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setTagStatus(CommonState.ENABLED);
        userTag.setTagLevel(TagLevel.AT);
        userTag.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setIsSystem(CommonFlag.YES);
        userTag.setAgentId(0L);
        userTag.setAgentCode("userCode");
        userTag.setAgentName("realName");
        userTag.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setReviewerId(0L);
        userTag.setReviewerCode("userCode");
        userTag.setReviewerName("realName");
        userTag.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setTenantCode("selectTenantCode");
        final Iterable<UserTag> userTags = Arrays.asList(userTag);
//        when(mockUserTagRepository.findAll(new BooleanBuilder(null))).thenReturn(userTags);

        // Configure ModelMapper.map(...).
        final TagResponse tagResponse1 = new TagResponse();
        tagResponse1.setId(0L);
        tagResponse1.setCode("code");
        tagResponse1.setTagStatus(TagStatus.BE_EFFECT);
        tagResponse1.setPriority(0);
        tagResponse1.setDescription("description");
        final List<TagResponse> tagResponses = Arrays.asList(tagResponse1);
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setTagStatus(CommonState.ENABLED);
        userTag1.setTagLevel(TagLevel.AT);
        userTag1.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setIsSystem(CommonFlag.YES);
        userTag1.setAgentId(0L);
        userTag1.setAgentCode("userCode");
        userTag1.setAgentName("realName");
        userTag1.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setReviewerId(0L);
        userTag1.setReviewerCode("userCode");
        userTag1.setReviewerName("realName");
        userTag1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setTenantCode("selectTenantCode");
        final List<UserTag> source = Arrays.asList(userTag1);
//        when(mockModelMapper.map(eq(source), any(Type.class))).thenReturn(tagResponses);

        // Run the test
        final List<TagResponse> result = userTagServiceUnderTest.getEffectTags(TagLevel.AT, userModel);


    }

    @Test
    public void testGetEffectTags_UserTagRepositoryReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .userCode("userCode")
                .selectTenantCode("selectTenantCode")
                .build();
        final TagResponse tagResponse = new TagResponse();
        tagResponse.setId(0L);
        tagResponse.setCode("code");
        tagResponse.setTagStatus(TagStatus.BE_EFFECT);
        tagResponse.setPriority(0);
        tagResponse.setDescription("description");
        final List<TagResponse> expectedResult = Arrays.asList(tagResponse);
//        when(mockUserTagRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Configure ModelMapper.map(...).
        final TagResponse tagResponse1 = new TagResponse();
        tagResponse1.setId(0L);
        tagResponse1.setCode("code");
        tagResponse1.setTagStatus(TagStatus.BE_EFFECT);
        tagResponse1.setPriority(0);
        tagResponse1.setDescription("description");
        final List<TagResponse> tagResponses = Arrays.asList(tagResponse1);
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setTagStatus(CommonState.ENABLED);
        userTag.setTagLevel(TagLevel.AT);
        userTag.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setIsSystem(CommonFlag.YES);
        userTag.setAgentId(0L);
        userTag.setAgentCode("userCode");
        userTag.setAgentName("realName");
        userTag.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setReviewerId(0L);
        userTag.setReviewerCode("userCode");
        userTag.setReviewerName("realName");
        userTag.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setTenantCode("selectTenantCode");
        final List<UserTag> source = Arrays.asList(userTag);
//        when(mockModelMapper.map(eq(source), any(Type.class))).thenReturn(tagResponses);

        // Run the test
        final List<TagResponse> result = userTagServiceUnderTest.getEffectTags(TagLevel.AT, userModel);


    }

    @Test
    public void testGetEffectTags_ModelMapperReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .userCode("userCode")
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure UserTagRepository.findAll(...).
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setTagStatus(CommonState.ENABLED);
        userTag.setTagLevel(TagLevel.AT);
        userTag.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setIsSystem(CommonFlag.YES);
        userTag.setAgentId(0L);
        userTag.setAgentCode("userCode");
        userTag.setAgentName("realName");
        userTag.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setReviewerId(0L);
        userTag.setReviewerCode("userCode");
        userTag.setReviewerName("realName");
        userTag.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setTenantCode("selectTenantCode");
        final Iterable<UserTag> userTags = Arrays.asList(userTag);
//        when(mockUserTagRepository.findAll(new BooleanBuilder(null))).thenReturn(userTags);

        // Configure ModelMapper.map(...).
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setTagStatus(CommonState.ENABLED);
        userTag1.setTagLevel(TagLevel.AT);
        userTag1.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setIsSystem(CommonFlag.YES);
        userTag1.setAgentId(0L);
        userTag1.setAgentCode("userCode");
        userTag1.setAgentName("realName");
        userTag1.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setReviewerId(0L);
        userTag1.setReviewerCode("userCode");
        userTag1.setReviewerName("realName");
        userTag1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setTenantCode("selectTenantCode");
        final List<UserTag> source = Arrays.asList(userTag1);
//        when(mockModelMapper.map(eq(source), any(Type.class))).thenReturn(Collections.emptyList());

        // Run the test
        final List<TagResponse> result = userTagServiceUnderTest.getEffectTags(TagLevel.AT, userModel);


    }

    @Test
    public void testGetTagApplyById() {
        // Setup
        final UserTagApply expectedResult = new UserTagApply();
        expectedResult.setId(0L);
        expectedResult.setTagId(0L);
        expectedResult.setCode("code");
        expectedResult.setPriority(0);
        expectedResult.setDescription("description");

        // Configure UserTagApplyRepository.findById(...).
        final UserTagApply userTagApply1 = new UserTagApply();
        userTagApply1.setId(0L);
        userTagApply1.setTagId(0L);
        userTagApply1.setCode("code");
        userTagApply1.setPriority(0);
        userTagApply1.setDescription("description");
        final Optional<UserTagApply> userTagApply = Optional.of(userTagApply1);
        when(mockUserTagApplyRepository.findById(0L)).thenReturn(userTagApply);

        // Run the test
        final UserTagApply result = userTagServiceUnderTest.getTagApplyById(0L);


    }

    @Test(expected = CjjClientException.class)
    public void testGetTagApplyById_UserTagApplyRepositoryReturnsAbsent() {
        // Setup
        when(mockUserTagApplyRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        userTagServiceUnderTest.getTagApplyById(0L);
    }

    @Test
    public void testGetTagApplyByTagId() {
        // Setup
        // Configure UserTagApplyRepository.findAll(...).
        final UserTagApply userTagApply = new UserTagApply();
        userTagApply.setId(0L);
        userTagApply.setTagId(0L);
        userTagApply.setCode("code");
        userTagApply.setPriority(0);
        userTagApply.setDescription("description");
        final Page<UserTagApply> userTagApplies = new PageImpl<>(Arrays.asList(userTagApply));
        when(mockUserTagApplyRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(userTagApplies);

        // Run the test
        final Page<UserTagApply> result = userTagServiceUnderTest.getTagApplyByTagId(0L, PageRequest.of(0, 1));

    }

    @Test
    public void testGetTagApplyByTagId_UserTagApplyRepositoryReturnsNoItems() {
        // Setup
        when(mockUserTagApplyRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(
                new PageImpl<>(Collections.emptyList()));

        // Run the test
        final Page<UserTagApply> result = userTagServiceUnderTest.getTagApplyByTagId(0L, PageRequest.of(0, 1));

    }
}
