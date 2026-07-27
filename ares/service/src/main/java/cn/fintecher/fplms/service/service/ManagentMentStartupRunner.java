package cn.fintecher.fplms.service.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * @Author: qijigui
 * @Date: 2018-09-12 11:32
 * @Description:
 */
@Component
public class ManagentMentStartupRunner implements CommandLineRunner {
    @Autowired
    private RoleService roleService;

    @Autowired
    private ResourceService resourceService;

    @Override
    public void run(String... strings) throws Exception {
        //服务启动更新一下Role resource缓存
        roleService.refreshRoleResourceCache();
        // 服务启动查询需要验证的URL并放入redis
        resourceService.refreshIsAuthenticationAllByResourceCache();
    }
}
