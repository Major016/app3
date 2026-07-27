package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.managentment.InnerssoUser;
import cn.fintecher.fplms.entity.managentment.QInnerssoUser;
import cn.fintecher.fplms.service.repository.InnerssoUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class InnerssoService {

    @Autowired
    private InnerssoUserRepository innerssoUserRepository;

    public InnerssoUser getInnerssoUser(String userName) {
        Optional<InnerssoUser> innerssoUser = innerssoUserRepository.findOne(QInnerssoUser.innerssoUser.userName.eq(userName).
                and(QInnerssoUser.innerssoUser.isDeleted.eq((byte)0)));
        return innerssoUser.isPresent() ? innerssoUser.get() : InnerssoUser.builder().build();
    }
}
