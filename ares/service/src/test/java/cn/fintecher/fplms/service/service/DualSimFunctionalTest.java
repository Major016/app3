package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.managentment.MobileAccount;
import cn.fintecher.fplms.service.repository.MobileAccountRepository;
import cn.fintecher.fplms.service.utils.WorkPhoneUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 双卡双待功能测试
 */
@RunWith(MockitoJUnitRunner.class)
public class DualSimFunctionalTest {

    @Mock
    private MobileAccountRepository mobileAccountRepository;

    @InjectMocks
    private WorkPhoneService workPhoneService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试1: WorkPhoneUtils.resolveCurrentSimSlot - 卡槽解析
     */
    @Test
    public void test01_ResolveCurrentSimSlot() {
        System.out.println("\n========== 测试1: 卡槽解析 ==========");
        
        // 场景1: null 默认为1
        assertEquals(1, WorkPhoneUtils.resolveCurrentSimSlot(null));
        System.out.println("✅ null -> 1");
        
        // 场景2: 1 保持1
        assertEquals(1, WorkPhoneUtils.resolveCurrentSimSlot(1));
        System.out.println("✅ 1 -> 1");
        
        // 场景3: 2 保持2
        assertEquals(2, WorkPhoneUtils.resolveCurrentSimSlot(2));
        System.out.println("✅ 2 -> 2");
        
        // 场景4: 非法值 默认为1
        assertEquals(1, WorkPhoneUtils.resolveCurrentSimSlot(0));
        assertEquals(1, WorkPhoneUtils.resolveCurrentSimSlot(3));
        assertEquals(1, WorkPhoneUtils.resolveCurrentSimSlot(999));
        System.out.println("✅ 非法值 -> 1");
    }

    /**
     * 测试2: WorkPhoneUtils.getSimPhoneBySlot - 根据卡槽获取手机号
     */
    @Test
    public void test02_GetSimPhoneBySlot() {
        System.out.println("\n========== 测试2: 根据卡槽获取手机号 ==========");
        
        cn.fintecher.fplms.entity.managentment.MobileAccount account = new cn.fintecher.fplms.entity.managentment.MobileAccount();
        account.setMobileNumber("13800138000");
        account.setMobileNumber2("13900139000");
        
        // 卡槽1
        String phone1 = WorkPhoneUtils.getSimPhoneBySlot(account, 1);
        assertEquals("13800138000", phone1);
        System.out.println("✅ 卡槽1: " + phone1);
        
        // 卡槽2
        String phone2 = WorkPhoneUtils.getSimPhoneBySlot(account, 2);
        assertEquals("13900139000", phone2);
        System.out.println("✅ 卡槽2: " + phone2);
        
        // null 账户
        String phoneNull = WorkPhoneUtils.getSimPhoneBySlot(null, 1);
        assertEquals("", phoneNull);
        System.out.println("✅ null账户返回空字符串");
    }

    /**
     * 测试3: WorkPhoneUtils.getCurrentSimPhone - 获取当前卡槽手机号
     */
    @Test
    public void test03_GetCurrentSimPhone() {
        System.out.println("\n========== 测试3: 获取当前卡槽手机号 ==========");
        
        cn.fintecher.fplms.entity.managentment.MobileAccount account = new cn.fintecher.fplms.entity.managentment.MobileAccount();
        account.setMobileNumber("13800138000");
        account.setMobileNumber2("13900139000");
        
        // 当前卡槽为1
        account.setCurrentSimSlot(1);
        String current1 = WorkPhoneUtils.getCurrentSimPhone(account);
        assertEquals("13800138000", current1);
        System.out.println("✅ 当前卡槽1: " + current1);
        
        // 当前卡槽为2
        account.setCurrentSimSlot(2);
        String current2 = WorkPhoneUtils.getCurrentSimPhone(account);
        assertEquals("13900139000", current2);
        System.out.println("✅ 当前卡槽2: " + current2);
        
        // 当前卡槽为null(默认1)
        account.setCurrentSimSlot(null);
        String currentNull = WorkPhoneUtils.getCurrentSimPhone(account);
        assertEquals("13800138000", currentNull);
        System.out.println("✅ 当前卡槽null(默认1): " + currentNull);
    }

    /**
     * 测试4: 卡槽2为空时的处理
     */
    @Test
    public void test04_Slot2Empty() {
        System.out.println("\n========== 测试4: 卡槽2为空的处理 ==========");
        
        cn.fintecher.fplms.entity.managentment.MobileAccount account = new cn.fintecher.fplms.entity.managentment.MobileAccount();
        account.setMobileNumber("13800138000");
        account.setMobileNumber2(null);  // 卡槽2未绑定
        account.setCurrentSimSlot(2);
        
        String phone2 = WorkPhoneUtils.getSimPhoneBySlot(account, 2);
        assertEquals("", phone2);
        System.out.println("✅ 卡槽2未绑定,返回空字符串: '" + phone2 + "'");
        
        // getCurrentSimPhone 也应该返回空
        String currentPhone = WorkPhoneUtils.getCurrentSimPhone(account);
        assertEquals("", currentPhone);
        System.out.println("✅ 当前卡槽2未绑定,getCurrentSimPhone返回空字符串");
    }

    /**
     * 测试5: 边界情况 - 所有字段都为null
     */
    @Test
    public void test05_AllFieldsNull() {
        System.out.println("\n========== 测试5: 所有字段为null的边界情况 ==========");
        
        cn.fintecher.fplms.entity.managentment.MobileAccount account = new cn.fintecher.fplms.entity.managentment.MobileAccount();
        // 所有字段都是null
        
        String phone1 = WorkPhoneUtils.getSimPhoneBySlot(account, 1);
        assertEquals("", phone1);
        System.out.println("✅ 卡槽1为null,返回空字符串");
        
        String phone2 = WorkPhoneUtils.getSimPhoneBySlot(account, 2);
        assertEquals("", phone2);
        System.out.println("✅ 卡槽2为null,返回空字符串");
        
        String currentPhone = WorkPhoneUtils.getCurrentSimPhone(account);
        assertEquals("", currentPhone);
        System.out.println("✅ 当前卡槽手机号为空字符串");
    }

    /**
     * 测试6: 完整场景 - 模拟用户切换卡槽的流程
     */
    @Test
    public void test06_CompleteScenario() {
        System.out.println("\n========== 测试6: 完整场景模拟 ==========");
        
        // 初始状态: 用户登录,当前在卡槽1
        cn.fintecher.fplms.entity.managentment.MobileAccount account = new cn.fintecher.fplms.entity.managentment.MobileAccount();
        account.setId(1L);
        account.setMobileNumber("13800138000");
        account.setMobileNumber2("13900139000");
        account.setCurrentSimSlot(1);
        
        System.out.println("初始状态:");
        System.out.println("  卡槽1: " + account.getMobileNumber());
        System.out.println("  卡槽2: " + account.getMobileNumber2());
        System.out.println("  当前卡槽: " + account.getCurrentSimSlot());
        
        // 步骤1: 获取当前使用的手机号
        String currentPhone = WorkPhoneUtils.getCurrentSimPhone(account);
        assertEquals("13800138000", currentPhone);
        System.out.println("✅ 步骤1: 当前使用手机号 = " + currentPhone);
        
        // 步骤2: 用户切换到卡槽2
        account.setCurrentSimSlot(2);
        String newCurrentPhone = WorkPhoneUtils.getCurrentSimPhone(account);
        assertEquals("13900139000", newCurrentPhone);
        System.out.println("✅ 步骤2: 切换到卡槽2,当前手机号 = " + newCurrentPhone);
        
        // 步骤3: 验证卡槽1的号码没有变化
        String slot1Phone = WorkPhoneUtils.getSimPhoneBySlot(account, 1);
        assertEquals("13800138000", slot1Phone);
        System.out.println("✅ 步骤3: 卡槽1手机号保持不变 = " + slot1Phone);
        
        // 步骤4: 切换回卡槽1
        account.setCurrentSimSlot(1);
        String backToSlot1 = WorkPhoneUtils.getCurrentSimPhone(account);
        assertEquals("13800138000", backToSlot1);
        System.out.println("✅ 步骤4: 切换回卡槽1 = " + backToSlot1);
    }
}
