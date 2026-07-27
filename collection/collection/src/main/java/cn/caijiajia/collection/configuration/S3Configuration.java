package cn.caijiajia.collection.configuration;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.awsservice.S3StoreMapper;
import cn.caijiajia.awsservice.S3StoreService;
import cn.caijiajia.awsservice.serializer.SerializerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.PropertyResolver;

/**
 * @Auther: roman.xu
 * @Date: 2019-06-18 16:17
 * @Description:
 */
@Configuration
public class S3Configuration {


    @Autowired
    private S3Service s3Service;

    @Autowired
    private PropertyResolver propertyResolver;

    private static final String URL_S3_PEOPLEBANK_BUCKET_KEY = "aws.s3.bucketName.peopleBank";

    private static final String URL_S3_FOTICRH_BUCKET_KEY = "aws.s3.bucketName.foticrh";

    private static final String URL_S3_INCR_BUCKET_KEY = "aws.s3.bucketName.creditdataInc";

    private static final String URL_S3_AVAYA_BUCKET_KEY = "aws.s3.bucketName.avaya";

    @Bean
    @ConditionalOnMissingBean(SerializerFactory.class)
    public SerializerFactory serializerFactory() {
        return new SerializerFactory();
    }


    @Bean("s3StoreServicePeopleBank")
    public S3StoreService s3StoreServiceCreditdata(SerializerFactory serializerFactory) {
        return new S3StoreService(s3Service, propertyResolver.getProperty(URL_S3_PEOPLEBANK_BUCKET_KEY),
                propertyResolver.getProperty(URL_S3_INCR_BUCKET_KEY),
                serializerFactory, false);
    }

    @Bean("s3BoStoreMapper")
    public S3StoreMapper s3StoreMapperCreditdata(@Qualifier("s3StoreServicePeopleBank") S3StoreService s3StoreServiceCreditdata) {
        return new S3StoreMapper(s3StoreServiceCreditdata,
                false, true);
    }

    @Bean("s3StoreServiceBankGateway")
    public S3StoreService s3StoreServiceBankGateway(SerializerFactory serializerFactory) {
        return new S3StoreService(s3Service, propertyResolver.getProperty(URL_S3_FOTICRH_BUCKET_KEY),
                propertyResolver.getProperty(URL_S3_INCR_BUCKET_KEY),
                serializerFactory, false);
    }

    @Bean("bankgatewayS3BoStoreMapper")
    public S3StoreMapper s3StoreMapperBankGateway(@Qualifier("s3StoreServiceBankGateway") S3StoreService s3StoreServiceBankGateway) {
        return new S3StoreMapper(s3StoreServiceBankGateway,
                false, true);
    }

    @Bean("recordS3StoreService")
    public S3StoreService recordS3StoreService(SerializerFactory serializerFactory) {
        return new S3StoreService(s3Service, propertyResolver.getProperty(URL_S3_AVAYA_BUCKET_KEY),
                propertyResolver.getProperty(URL_S3_INCR_BUCKET_KEY),
                serializerFactory, true);
    }

    @Bean("recordS3BoStoreMapper")
    public S3StoreMapper recordS3BoStoreMapper(@Qualifier("recordS3StoreService") S3StoreService recordS3StoreService) {
        return new S3StoreMapper(recordS3StoreService,
                false, false);
    }

}
