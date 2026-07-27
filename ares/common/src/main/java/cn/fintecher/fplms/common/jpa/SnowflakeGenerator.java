package cn.fintecher.fplms.common.jpa;

import cn.izern.sequence.Sequence;
import org.hibernate.HibernateException;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.id.IdentifierGenerator;

import java.io.Serializable;

/**
 * @Author: qijigui
 * @Date: 2018-09-03 16:30
 * @Description:
 */
public class SnowflakeGenerator implements IdentifierGenerator {
    public static final String TYPE = "cn.fintecher.fplms.common.jpa.SnowflakeGenerator";
    private Sequence sequence = new Sequence();


    @Override
    public Serializable generate(SharedSessionContractImplementor sharedSessionContractImplementor, Object o) throws HibernateException {
        return sequence.nextId();
    }
}
