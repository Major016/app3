package cn.fintecher.fplms.entity.config;


import org.hibernate.MappingException;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.id.IdentityGenerator;

import java.io.Serializable;

public class CustomIDGenerator extends IdentityGenerator {

    @Override
    public Serializable generate(SharedSessionContractImplementor session, Object obj) throws MappingException {
        Serializable id = session.getEntityPersister(null, obj).getClassMetadata().getIdentifier(obj, session);

        if (id != null && Integer.parseInt(id.toString()) > 0) {
            return id;
        } else {
            return super.generate(session, obj);
        }
    }

}
