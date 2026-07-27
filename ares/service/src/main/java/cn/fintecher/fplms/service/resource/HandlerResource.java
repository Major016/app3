package cn.fintecher.fplms.service.resource;

import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.entity.domain.Handle;
import cn.fintecher.fplms.entity.domain.QHandle;
import cn.fintecher.fplms.service.repository.HandleRepository;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Service("handlerResource")
public class HandlerResource {

    @Autowired
    private HandleRepository handleRepository;

    public void updateHandlerSwitchCase(@RequestParam List<Long> userIds, @RequestParam SwitchState commonState) {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QHandle.handle.userId.in(userIds));
        List<Handle> handleList = Lists.newArrayList(handleRepository.findAll(booleanBuilder));
//        handleList.forEach(handle ->{
//            handle.setCaseSwitch(commonState);
//        });
        if(!handleList.isEmpty()){
            handleRepository.saveAll(handleList);
        }
    }
}
