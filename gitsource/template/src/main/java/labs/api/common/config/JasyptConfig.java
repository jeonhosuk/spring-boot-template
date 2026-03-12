package labs.api.common.config;

import com.ulisesbocchio.jasyptspringboot.annotation.EnableEncryptableProperties;
import org.jasypt.encryption.StringEncryptor;
import org.jasypt.encryption.pbe.PooledPBEStringEncryptor;
import org.jasypt.encryption.pbe.config.SimpleStringPBEConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableEncryptableProperties
public class JasyptConfig {

    @Bean(name = "jasyptStringEncryptor")
    public StringEncryptor stringEncryptor() {
        // VM option 우선, 없으면 환경변수
        String pwd = System.getProperty("jasypt.encryptor.password");
        if (pwd == null || pwd.isEmpty()) {
            pwd = System.getenv("JASYPT_ENCRYPTOR_PASSWORD");
        }
        if (pwd == null || pwd.isEmpty()) {
            throw new IllegalStateException("JASYPT_ENCRYPTOR_PASSWORD 환경변수 또는 VM 옵션이 설정되지 않았습니다.");
        }

        SimpleStringPBEConfig config = new SimpleStringPBEConfig();
        config.setPassword(pwd);
        config.setAlgorithm("PBEWithMD5AndDES");
        config.setKeyObtentionIterations("1000");
        config.setPoolSize("1");
        config.setProviderName("SunJCE");
        config.setSaltGeneratorClassName("org.jasypt.salt.RandomSaltGenerator");
        config.setIvGeneratorClassName("org.jasypt.iv.NoIvGenerator");
        config.setStringOutputType("base64");

        PooledPBEStringEncryptor encryptor = new PooledPBEStringEncryptor();
        encryptor.setConfig(config);
        return encryptor;
    }
}
