package cn.fintecher.fplms.service.service.node;

import cn.fintecher.fplms.entity.managentment.User;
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

/**
 * 查找持卡人
 */
@LiteflowComponent("workCallInQueryMobileUser")
public class WorkCallInQueryMobileUserNodeCond extends NodeCondComponent {
    @Autowired
    private MobileAccountRepository mobileAccountRepository;
    @Autowired
    private UserRepository userRepository;
    @Override
    public String processCond() throws Exception {
        WorkCallInMsg workCallInMsg = this.getSlot().getRequestData();
        WorkCallInSlot workCallInSlot = this.getSlot();

        User user = getMobileUserInfo(workCallInMsg.getDeviceId());
        if(user==null){
            return "workCallInEnd";
        }
        workCallInSlot.setUser(user);
        return "updateCallRecordAndNoticeXml";
    }

    /**
     * 查询持卡人
     * @param mobileNumber
     * @return
     */
    public User getMobileUserInfo(String devcieId){
        String userName =mobileAccountRepository.findUserNameByDeviceId(devcieId);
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
