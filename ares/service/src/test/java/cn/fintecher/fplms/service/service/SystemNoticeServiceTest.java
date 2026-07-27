package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.MessageType;
import cn.fintecher.fplms.common.enums.PublishStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.WebSocketMessage;
import cn.fintecher.fplms.entity.domain.SystemNotice;
import cn.fintecher.fplms.service.model.request.SystemNoticeQueryReq;
import cn.fintecher.fplms.service.model.request.SystemNoticeRequest;
import cn.fintecher.fplms.service.model.response.SystemNoticeResponse;
import cn.fintecher.fplms.service.repository.SystemNoticeRepository;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Type;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SystemNoticeServiceTest {

    @Mock
    private SystemNoticeRepository mockSystemNoticeRepository;
    @Mock
    private ModelMapper mockModelMapper;
    @Mock
    private WebSocketService mockWebSocketService;
    @Mock
    private RedisTemplate<String, Object> mockJacksonObjectRedisTemplate;

    @Mock
    private HashOperations<String, Object, Object> mockValueOps;

    @InjectMocks
    private SystemNoticeService systemNoticeServiceUnderTest;

    @Before
    public void setUp() throws Exception {
        ReflectionTestUtils.setField(systemNoticeServiceUnderTest, "port", "port");
    }

    @Test
    public void testSaveSystemNotice() {
        // Setup
        final SystemNoticeRequest systemNoticeRequest = new SystemNoticeRequest();
        systemNoticeRequest.setId(0L);
        systemNoticeRequest.setNoticeDueTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNoticeRequest.setNoticeContent("noticeContent");
        systemNoticeRequest.setPublishStatus(PublishStatus.NOT_PUBLISH);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .build();

        // Configure SystemNoticeRepository.findById(...).
        final SystemNotice systemNotice1 = new SystemNotice();
        systemNotice1.setId(0L);
        systemNotice1.setNoticeContent("noticeContent");
        systemNotice1.setPublishStatus(PublishStatus.NOT_PUBLISH);
        systemNotice1.setUpdateId(0L);
        systemNotice1.setUpdateRealName("realName");
        systemNotice1.setPublishTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice1.setNoticeDueTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice1.setCreatedRealName("realName");
        systemNotice1.setCreatedId(0L);
        systemNotice1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice1.setIsDelete(0);
        final Optional<SystemNotice> systemNotice = Optional.of(systemNotice1);
//        when(mockSystemNoticeRepository.findById(0L)).thenReturn(systemNotice);

//        when(mockJacksonObjectRedisTemplate.opsForHash()).thenReturn(mockValueOps);

        // Run the test
        systemNoticeServiceUnderTest.saveSystemNotice(systemNoticeRequest, userModel);


    }


    @Test
    public void testUpdateSystemNoticeStatus() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .build();

        // Configure SystemNoticeRepository.findById(...).
        final SystemNotice systemNotice1 = new SystemNotice();
        systemNotice1.setId(0L);
        systemNotice1.setNoticeContent("noticeContent");
        systemNotice1.setPublishStatus(PublishStatus.NOT_PUBLISH);
        systemNotice1.setUpdateId(0L);
        systemNotice1.setUpdateRealName("realName");
        systemNotice1.setPublishTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice1.setNoticeDueTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice1.setCreatedRealName("realName");
        systemNotice1.setCreatedId(0L);
        systemNotice1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice1.setIsDelete(0);
        final Optional<SystemNotice> systemNotice = Optional.of(systemNotice1);
        when(mockSystemNoticeRepository.findById(anyLong())).thenReturn(systemNotice);

        // Configure SystemNoticeRepository.findAll(...).
        final SystemNotice systemNotice2 = new SystemNotice();
        systemNotice2.setId(0L);
        systemNotice2.setNoticeContent("noticeContent");
        systemNotice2.setPublishStatus(PublishStatus.NOT_PUBLISH);
        systemNotice2.setUpdateId(0L);
        systemNotice2.setUpdateRealName("realName");
        systemNotice2.setPublishTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice2.setNoticeDueTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice2.setCreatedRealName("realName");
        systemNotice2.setCreatedId(0L);
        systemNotice2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice2.setIsDelete(0);
        final Iterable<SystemNotice> systemNotices = Arrays.asList(systemNotice2);
//        when(mockSystemNoticeRepository.findAll(any(Predicate.class))).thenReturn(systemNotices);

        // Run the test
        systemNoticeServiceUnderTest.updateSystemNoticeStatus(0L, PublishStatus.NOT_PUBLISH, userModel);


    }


    @Test
    public void testUpdateSystemNoticeStatus_SystemNoticeRepositoryFindAllReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .build();

        // Configure SystemNoticeRepository.findById(...).
        final SystemNotice systemNotice1 = new SystemNotice();
        systemNotice1.setId(0L);
        systemNotice1.setNoticeContent("noticeContent");
        systemNotice1.setPublishStatus(PublishStatus.NOT_PUBLISH);
        systemNotice1.setUpdateId(0L);
        systemNotice1.setUpdateRealName("realName");
        systemNotice1.setPublishTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice1.setNoticeDueTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice1.setCreatedRealName("realName");
        systemNotice1.setCreatedId(0L);
        systemNotice1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice1.setIsDelete(0);
        final Optional<SystemNotice> systemNotice = Optional.of(systemNotice1);
        when(mockSystemNoticeRepository.findById(0L)).thenReturn(systemNotice);

//        when(mockSystemNoticeRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        systemNoticeServiceUnderTest.updateSystemNoticeStatus(0L, PublishStatus.NOT_PUBLISH, userModel);


    }

    @Test
    public void testGetSystemNotice() {
        // Setup
        final SystemNoticeQueryReq req = new SystemNoticeQueryReq();
        req.setId(0L);
        req.setNoticeContent("noticeContent");
        req.setPublishStatus(PublishStatus.NOT_PUBLISH);
        req.setBeginTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        req.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Configure SystemNoticeRepository.findAll(...).
        final SystemNotice systemNotice = new SystemNotice();
        systemNotice.setId(0L);
        systemNotice.setNoticeContent("noticeContent");
        systemNotice.setPublishStatus(PublishStatus.NOT_PUBLISH);
        systemNotice.setUpdateId(0L);
        systemNotice.setUpdateRealName("realName");
        systemNotice.setPublishTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice.setNoticeDueTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice.setCreatedRealName("realName");
        systemNotice.setCreatedId(0L);
        systemNotice.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice.setIsDelete(0);
        final Page<SystemNotice> systemNotices = new PageImpl<>(Arrays.asList(systemNotice));
        when(mockSystemNoticeRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(systemNotices);

        // Configure ModelMapper.map(...).
        final SystemNoticeResponse systemNoticeResponse = new SystemNoticeResponse();
        systemNoticeResponse.setId(0L);
        systemNoticeResponse.setNoticeContent("noticeContent");
        systemNoticeResponse.setPublishStatus(PublishStatus.NOT_PUBLISH);
        systemNoticeResponse.setNoticeDueTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNoticeResponse.setCreatedRealName("createdRealName");
        final List<SystemNoticeResponse> systemNoticeResponses = Arrays.asList(systemNoticeResponse);
        final SystemNotice systemNotice1 = new SystemNotice();
        systemNotice1.setId(0L);
        systemNotice1.setNoticeContent("noticeContent");
        systemNotice1.setPublishStatus(PublishStatus.NOT_PUBLISH);
        systemNotice1.setUpdateId(0L);
        systemNotice1.setUpdateRealName("realName");
        systemNotice1.setPublishTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice1.setNoticeDueTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice1.setCreatedRealName("realName");
        systemNotice1.setCreatedId(0L);
        systemNotice1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice1.setIsDelete(0);
        final List<SystemNotice> source = Arrays.asList(systemNotice1);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(systemNoticeResponses);

        // Run the test
        final Page<SystemNoticeResponse> result = systemNoticeServiceUnderTest.getSystemNotice(req,
                PageRequest.of(0, 1));

    }

    @Test
    public void testGetSystemNotice_SystemNoticeRepositoryReturnsNoItems() {
        // Setup
        final SystemNoticeQueryReq req = new SystemNoticeQueryReq();
        req.setId(0L);
        req.setNoticeContent("noticeContent");
        req.setPublishStatus(PublishStatus.NOT_PUBLISH);
        req.setBeginTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        req.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        when(mockSystemNoticeRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Configure ModelMapper.map(...).
        final SystemNoticeResponse systemNoticeResponse = new SystemNoticeResponse();
        systemNoticeResponse.setId(0L);
        systemNoticeResponse.setNoticeContent("noticeContent");
        systemNoticeResponse.setPublishStatus(PublishStatus.NOT_PUBLISH);
        systemNoticeResponse.setNoticeDueTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNoticeResponse.setCreatedRealName("createdRealName");
        final List<SystemNoticeResponse> systemNoticeResponses = Arrays.asList(systemNoticeResponse);
        final SystemNotice systemNotice = new SystemNotice();
        systemNotice.setId(0L);
        systemNotice.setNoticeContent("noticeContent");
        systemNotice.setPublishStatus(PublishStatus.NOT_PUBLISH);
        systemNotice.setUpdateId(0L);
        systemNotice.setUpdateRealName("realName");
        systemNotice.setPublishTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice.setNoticeDueTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice.setCreatedRealName("realName");
        systemNotice.setCreatedId(0L);
        systemNotice.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice.setIsDelete(0);
        final List<SystemNotice> source = Arrays.asList(systemNotice);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(systemNoticeResponses);

        // Run the test
        final Page<SystemNoticeResponse> result = systemNoticeServiceUnderTest.getSystemNotice(req,
                PageRequest.of(0, 1));

    }

    @Test
    public void testGetSystemNotice_ModelMapperReturnsNoItems() {
        // Setup
        final SystemNoticeQueryReq req = new SystemNoticeQueryReq();
        req.setId(0L);
        req.setNoticeContent("noticeContent");
        req.setPublishStatus(PublishStatus.NOT_PUBLISH);
        req.setBeginTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        req.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Configure SystemNoticeRepository.findAll(...).
        final SystemNotice systemNotice = new SystemNotice();
        systemNotice.setId(0L);
        systemNotice.setNoticeContent("noticeContent");
        systemNotice.setPublishStatus(PublishStatus.NOT_PUBLISH);
        systemNotice.setUpdateId(0L);
        systemNotice.setUpdateRealName("realName");
        systemNotice.setPublishTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice.setNoticeDueTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice.setCreatedRealName("realName");
        systemNotice.setCreatedId(0L);
        systemNotice.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice.setIsDelete(0);
        final Page<SystemNotice> systemNotices = new PageImpl<>(Arrays.asList(systemNotice));
        when(mockSystemNoticeRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(systemNotices);

        // Configure ModelMapper.map(...).
        final SystemNotice systemNotice1 = new SystemNotice();
        systemNotice1.setId(0L);
        systemNotice1.setNoticeContent("noticeContent");
        systemNotice1.setPublishStatus(PublishStatus.NOT_PUBLISH);
        systemNotice1.setUpdateId(0L);
        systemNotice1.setUpdateRealName("realName");
        systemNotice1.setPublishTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice1.setNoticeDueTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice1.setCreatedRealName("realName");
        systemNotice1.setCreatedId(0L);
        systemNotice1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice1.setIsDelete(0);
        final List<SystemNotice> source = Arrays.asList(systemNotice1);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(Collections.emptyList());

        // Run the test
        final Page<SystemNoticeResponse> result = systemNoticeServiceUnderTest.getSystemNotice(req,
                PageRequest.of(0, 1));

    }

    @Test
    public void testSendMessageToWeb() {
        // Setup
        // Configure SystemNoticeRepository.findAll(...).
        final SystemNotice systemNotice = new SystemNotice();
        systemNotice.setId(0L);
        systemNotice.setNoticeContent("noticeContent");
        systemNotice.setPublishStatus(PublishStatus.NOT_PUBLISH);
        systemNotice.setUpdateId(0L);
        systemNotice.setUpdateRealName("realName");
        systemNotice.setPublishTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice.setNoticeDueTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice.setCreatedRealName("realName");
        systemNotice.setCreatedId(0L);
        systemNotice.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice.setIsDelete(0);
        final Iterable<SystemNotice> systemNotices = Arrays.asList(systemNotice);
//        when(mockSystemNoticeRepository.findAll(any(Predicate.class))).thenReturn(systemNotices);

        // Run the test
        systemNoticeServiceUnderTest.sendMessageToWeb(0L, PublishStatus.NOT_PUBLISH);


    }

    @Test
    public void testSendMessageToWeb_SystemNoticeRepositoryReturnsNoItems() {
        // Setup
//        when(mockSystemNoticeRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        systemNoticeServiceUnderTest.sendMessageToWeb(0L, PublishStatus.NOT_PUBLISH);


    }

    @Test
    public void testSendMessageToLogin() {
        // Setup
        // Configure SystemNoticeRepository.findAll(...).
        final SystemNotice systemNotice = new SystemNotice();
        systemNotice.setId(0L);
        systemNotice.setNoticeContent("noticeContent");
        systemNotice.setPublishStatus(PublishStatus.NOT_PUBLISH);
        systemNotice.setUpdateId(0L);
        systemNotice.setUpdateRealName("realName");
        systemNotice.setPublishTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice.setNoticeDueTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice.setCreatedRealName("realName");
        systemNotice.setCreatedId(0L);
        systemNotice.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemNotice.setIsDelete(0);
        final Iterable<SystemNotice> systemNotices = Arrays.asList(systemNotice);
//        when(mockSystemNoticeRepository.findAll(any(Predicate.class))).thenReturn(systemNotices);



    }


}
