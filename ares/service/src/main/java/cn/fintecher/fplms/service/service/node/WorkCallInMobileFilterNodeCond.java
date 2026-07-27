package cn.fintecher.fplms.service.service.node;

import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.repository.MobileAccountRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.service.node.slot.WorkCallInMsg;
import cn.fintecher.fplms.service.service.node.slot.WorkCallInSlot;
import cn.hutool.core.collection.CollectionUtil;
import com.yomahub.liteflow.annotation.LiteflowComponent;
import com.yomahub.liteflow.core.NodeCondComponent;
import jodd.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.regex.Pattern;

/**
 * 过滤手机号
 */
@LiteflowComponent("workCallInMobileFilter")
public class WorkCallInMobileFilterNodeCond extends NodeCondComponent {
    @Autowired
    private Configs configs;
    @Autowired
    private MobileAccountRepository mobileAccountRepository;
    @Autowired
    private UserRepository userRepository;

    @Override
    public String processCond() throws Exception {
        //String regexMobile="^1\\d{10}$";//写到配置文件
        WorkCallInMsg workCallInMsg = this.getSlot().getRequestData();
        WorkCallInSlot workCallInSlot = this.getSlot();

        if(Pattern.matches(configs.getWorkPhoneCallInPhoneRule(),workCallInMsg.getPhone())){
            return "workCallInQueryCallInUserXml";
        }else{
            //持卡人
            workCallInSlot.setUser(getMobileUserInfo(workCallInMsg.getDeviceId()));
            return "workCallInUpdatePlcCallInRecord";
        }

    }

    /**
     * 查询持卡人
     * @param mobileNumber
     * @return
     */
    public User getMobileUserInfo(String deviceId){
        String userName =mobileAccountRepository.findUserNameByDeviceId(deviceId);
        if(StringUtil.isBlank(userName)){
            return null;
        }
        List<User> users=userRepository.findByUserName(userName);
        if(CollectionUtil.isEmpty(users)){
            return null;
        }
        return users.get(0);
    }



}
