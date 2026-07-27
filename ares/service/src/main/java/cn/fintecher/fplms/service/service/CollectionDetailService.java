package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.CollectionDetail;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.repository.CollectionDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Author: chenyuhu
 * @Date: 2021/6/15 15:35
 * @Description:
 */
@Service
@EnableAsync
public class CollectionDetailService {

    @Autowired
    private CollectionDetailRepository collectionDetailRepository;

    @Async
    public void saveCollectionDetail(List<User> userList, Long taskLogId,RuleCode ruleCode){
        if (userList.isEmpty() || taskLogId == null) {
            return;
        }
       List<CollectionDetail> collectionDetails = new ArrayList<>();
       userList.forEach(user -> {
           CollectionDetail detail = new CollectionDetail();
           detail.setUserId(user.getId());
           detail.setRealName(user.getRealName());
           detail.setCaseSwitch(user.getCaseSwitch());
           detail.setProportion(user.getProportion());
           detail.setTaskId(taskLogId);
           detail.setCreatedAt(new Date());
           detail.setUpdatedAt(new Date());
           detail.setRuleCode(ruleCode.getRuleCode());
           collectionDetails.add(detail);
       });
     collectionDetailRepository.saveAll(collectionDetails);
    }

}
