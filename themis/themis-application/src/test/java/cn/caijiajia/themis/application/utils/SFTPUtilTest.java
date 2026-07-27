package cn.caijiajia.themis.application.utils;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.domain.system.SftpServer;
import org.junit.Assert;
import org.junit.Test;

/**
 * SFTPUtil 单元测试
 *
 * 主要测试：
 * 1. 构造函数
 * 2. ProgressMonitor 功能
 * 3. 登录超时功能（集成测试）
 */
public class SFTPUtilTest {

    /**
     * 测试使用用户名密码构造
     */
    @Test
    public void testConstructor_WithPassword() {
        SFTPUtil util = new SFTPUtil("testUser", "testPassword", "testHost", 22);
        Assert.assertNotNull(util);
    }

    /**
     * 测试使用私钥构造
     */
    @Test
    public void testConstructor_WithPrivateKey() {
        SFTPUtil util = new SFTPUtil("testUser", "testHost", 22, "/path/to/privateKey");
        Assert.assertNotNull(util);
    }

    /**
     * 测试使用 SftpServer 对象构造
     */
    @Test
    public void testConstructor_WithSftpServer() {
        SftpServer sftpServer = new SftpServer();
        sftpServer.setUsername("serverUser");
        sftpServer.setPassword("serverPassword");
        sftpServer.setHost("serverHost");
        sftpServer.setPort(2222);

        SFTPUtil util = new SFTPUtil(sftpServer);
        Assert.assertNotNull(util);
    }

    /**
     * 测试无参构造
     */
    @Test
    public void testConstructor_NoArgs() {
        SFTPUtil util = new SFTPUtil();
        Assert.assertNotNull(util);
    }

    /**
     * 测试登出功能 - 空对象不应抛异常
     */
    @Test
    public void testLogout_WithNullObjects() {
        SFTPUtil sftpUtil = new SFTPUtil("testUser", "testPassword", "testHost", 22);
        // 在没有登录的情况下调用 logout，不应该抛出异常
        sftpUtil.logout();
    }

    /**
     * 测试登录失败 - 无效的主机（集成测试）
     * 验证超时配置是否生效
     *
     * 注意：这个测试会实际尝试连接网络，因此需要较长时间
     * 如果不想运行集成测试，可以在运行 mvn test 时使用 -Dtest=!*IntegrationTest
     */
    @Test(expected = CjjClientException.class)
    public void testLogin_InvalidHost_ShouldTimeoutQuickly() {
        // 使用一个不可达的 IP 地址来测试超时 (192.0.2.0/24 是 TEST-NET-1，保留用于文档)
        SFTPUtil sftpUtil = new SFTPUtil("testUser", "testPassword", "192.0.2.1", 22);

        long startTime = System.currentTimeMillis();
        try {
            sftpUtil.login();
        } catch (CjjClientException e) {
            long duration = System.currentTimeMillis() - startTime;
            // 验证超时时间在合理范围内（应该在 3-15 秒之间）
            System.out.println("连接超时耗时: " + duration + "ms");
            Assert.assertTrue("超时时间应该小于 15 秒，实际为: " + duration + "ms",
                            duration < 15000);
            Assert.assertTrue("超时时间应该大于 2 秒，实际为: " + duration + "ms",
                            duration > 2000);
            throw e;
        } finally {
            sftpUtil.logout();
        }
    }

    /**
     * 测试登录失败 - 无效的端口（集成测试）
     *
     * 这个测试会更快失败，因为连接会被拒绝
     */
    @Test(expected = CjjClientException.class)
    public void testLogin_InvalidPort_ShouldTimeoutQuickly() {
        // 使用 localhost 但是一个通常不会开放的高端口
        SFTPUtil sftpUtil = new SFTPUtil("testUser", "testPassword", "127.0.0.1", 54321);

        long startTime = System.currentTimeMillis();
        try {
            sftpUtil.login();
        } catch (CjjClientException e) {
            long duration = System.currentTimeMillis() - startTime;
            System.out.println("连接失败耗时: " + duration + "ms");
            // 端口拒绝连接通常很快，应该小于10秒
            Assert.assertTrue("失败时间应该小于 10 秒，实际为: " + duration + "ms",
                            duration < 10000);
            throw e;
        } finally {
            sftpUtil.logout();
        }
    }

    /**
     * 测试 ProgressMonitor 初始化
     */
    @Test
    public void testProgressMonitor_Init() {
        SFTPUtil.ProgressMonitor monitor = new SFTPUtil.ProgressMonitor(1000L, "/test/file.txt");
        // 测试 init 方法不抛出异常
        monitor.init(0, "source", "dest", 1000L);
        monitor.init(1, "put", "/remote/path", 1000L);
        monitor.init(2, "get", "/local/path", 500L);
    }

    /**
     * 测试 ProgressMonitor 计数
     */
    @Test
    public void testProgressMonitor_Count() {
        SFTPUtil.ProgressMonitor monitor = new SFTPUtil.ProgressMonitor(1000L, "/test/file.txt");

        // 测试多次计数
        boolean result1 = monitor.count(100);
        Assert.assertTrue("count 应该返回 true", result1);

        boolean result2 = monitor.count(200);
        Assert.assertTrue("count 应该返回 true", result2);

        boolean result3 = monitor.count(700);
        Assert.assertTrue("count 应该返回 true", result3);

        // 测试总数达到 100%
        boolean result4 = monitor.count(0);
        Assert.assertTrue("count 应该返回 true", result4);
    }

    /**
     * 测试 ProgressMonitor 结束
     */
    @Test
    public void testProgressMonitor_End() {
        SFTPUtil.ProgressMonitor monitor = new SFTPUtil.ProgressMonitor(1000L, "/test/file.txt");
        monitor.count(500);
        monitor.count(500);
        // 测试 end 方法不抛出异常
        monitor.end();
    }

    /**
     * 测试 ProgressMonitor 的百分比计算
     */
    @Test
    public void testProgressMonitor_PercentageCalculation() {
        long totalBytes = 10000L;
        SFTPUtil.ProgressMonitor monitor = new SFTPUtil.ProgressMonitor(totalBytes, "/test/large-file.zip");

        // 模拟传输过程
        monitor.init(0, "source", "dest", totalBytes);

        // 传输 25%
        monitor.count(2500);

        // 传输 50%
        monitor.count(2500);

        // 传输 75%
        monitor.count(2500);

        // 传输 100%
        monitor.count(2500);

        monitor.end();
    }
}
