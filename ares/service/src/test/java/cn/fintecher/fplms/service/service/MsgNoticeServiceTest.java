package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.MsgNoticeRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;

import java.util.HashSet;
import java.util.Set;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class MsgNoticeServiceTest {
    @Mock
    private MsgNoticeRepository msgNoticeRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private WebSocketService webSocketService;
    @Mock
    private ModelMapper modelMapper;
    @Mock
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Mock
    private Configs configs;

    @InjectMocks
    private MsgNoticeService msgNoticeService;


    @Test
    public void testSaveMsgNotice() {
        // 创建测试用的MsgNotice对象
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setUserId(1L);
        MsgNoticeType noticeType = MsgNoticeType.TASK;
        msgNotice.setNoticeType(noticeType);

        // 配置mock行为，当调用msgNoticeRepository.save时，返回null（假设保存成功）
        when(msgNoticeRepository.save(any(MsgNotice.class))).thenReturn(null);

        // 调用被测方法
        msgNoticeService.saveMsgNotice(msgNotice);

        // 验证msgNoticeRepository.save方法被正确调用
        verify(msgNoticeRepository).save(msgNotice);
    }

    @Test
    public void testSaveMsgNoticeNotSave() {
        // 创建测试用的MsgNotice对象
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setUserId(1L);
        MsgNoticeType noticeType = MsgNoticeType.TASK;
        msgNotice.setNoticeType(noticeType);

        Set<Long> virtualAgency = new HashSet<>();
        virtualAgency.add(1L);
        // 配置mock行为，当调用msgNoticeRepository.save时，返回null（假设保存成功）
        when(configs.getVirtualAgency()).thenReturn(virtualAgency);

        // 调用被测方法
        msgNoticeService.saveMsgNotice(msgNotice);
    }


//    @Test
//    public void testSaveMsgNoticePop() {
//        // Create a list of MsgNotice objects
//        List<MsgNotice> msgNoticeList = new ArrayList<>();
//        MsgNotice msgNotice1 = new MsgNotice();
//        msgNotice1.setUserId(1L);
//        msgNotice1.setNoticeType(MsgNoticeType.TASK);
//        msgNotice1.setNoticeTime(new Date());
//        msgNoticeList.add(msgNotice1);
//
//        MsgNotice msgNotice2 = new MsgNotice();
//        msgNotice2.setUserId(1L);
//        msgNotice2.setNoticeType(MsgNoticeType.BUSINESS);
//        msgNotice2.setNoticeTime(new Date());
//        msgNoticeList.add(msgNotice2);
//
//        // Mock the behavior of msgNoticeRepository.save()
//        doNothing().when(msgNoticeRepository).save(any());
//
//        // Call the method to be tested
//        msgNoticeService.saveMsgNoticePop(msgNoticeList);
//
//        // Verify that msgNoticeRepository.save() is called twice
//        verify(msgNoticeRepository, times(2)).save(any());
//
//        // Verify that sendMessageToWeb() and sendMessageToWeb1() are called with the correct arguments
//        verify(msgNoticeService).sendMessageToWeb(eq(1L), eq(MessageType.TASK_NOTICE), eq(MsgNoticeType.TASK));
//        verify(msgNoticeService).sendMessageToWeb1(eq(1L));
//    }
//
//
//    @Test
//    public void testGetAdminMsgWithEmptyAdminList() {
//        Long deptId = 1L;
//        MsgNotice msgNotice = new MsgNotice();
//
//        List<User> adminList = new ArrayList<>();
//        Mockito.when(userRepository.findByDeptIdAndIDAdming(deptId, 1)).thenReturn(adminList);
//        User user = new User();
//        user.setId(2L);
//        Mockito.when(userRepository.findDeptOwnerBydeptId(deptId)).thenReturn(user);
//
//        List<MsgNotice> result = msgNoticeService.getAdminMsg(msgNotice, deptId);
//
//        MsgNotice expectedMsgNotice = new MsgNotice();
//        BeanUtils.copyProperties(msgNotice, expectedMsgNotice);
//        expectedMsgNotice.setId(null);
//        expectedMsgNotice.setUserId(user.getId());
//
//        List<MsgNotice> expected = Lists.newArrayList(expectedMsgNotice);
//
//        Mockito.verify(userRepository).findByDeptIdAndIDAdming(deptId, 1);
//        Mockito.verify(userRepository).findDeptOwnerBydeptId(deptId);
//
//        assertEquals(expected, result);
//    }
//
//    @Test
//    public void testGetAdminMsgWithNonEmptyAdminList() {
//        Long deptId = 1L;
//        MsgNotice msgNotice = new MsgNotice();
//
//        List<User> adminList = new ArrayList<>();
//        adminList.add(new User());
//        Mockito.when(userRepository.findByDeptIdAndIDAdming(deptId, 1)).thenReturn(adminList);
//        Mockito.when(userRepository.findDeptOwnerBydeptId(deptId)).thenReturn(null);
//
//        List<MsgNotice> result = msgNoticeService.getAdminMsg(msgNotice, deptId);
//
//        List<MsgNotice> expected = adminList.stream()
//                .map(u -> {
//                    MsgNotice adminMsgNotice = new MsgNotice();
//                    BeanUtils.copyProperties(msgNotice, adminMsgNotice);
//                    adminMsgNotice.setId(null);
//                    adminMsgNotice.setUserId(u.getId());
//                    return adminMsgNotice;
//                })
//                .collect(Collectors.toList());
//
//        Mockito.verify(userRepository).findByDeptIdAndIDAdming(deptId, 1);
//        Mockito.verify(userRepository).findDeptOwnerBydeptId(deptId);
//
//        assertEquals(expected, result);
//    }
//
//    @Test
//    public void testSendAsyncMsg() {
//        List<MsgNotice> msgNoticeList = new ArrayList<>();
//        msgNoticeList.add(new MsgNotice());
//
//        doNothing().when(msgNoticeService).saveMsgNotice(any(MsgNotice.class));
//
//        msgNoticeService.sendAsyncMsg(msgNoticeList);
//
//        verify(msgNoticeService, times(1)).saveMsgNotice(any(MsgNotice.class));
//    }


}
