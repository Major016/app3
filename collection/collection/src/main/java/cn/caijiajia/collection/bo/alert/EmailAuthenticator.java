package cn.caijiajia.collection.bo.alert;

import javax.mail.Authenticator;
import javax.mail.PasswordAuthentication;

/**
 * Created by markfang on 16/1/7.
 */
public class EmailAuthenticator extends Authenticator {

    private String account;
    private String password;

    public EmailAuthenticator(String account, String password){

        this.account = account;
        this.password = password;

    }

    @Override
    protected PasswordAuthentication getPasswordAuthentication() {
        return new PasswordAuthentication(getAccount(), getPassword());
    }

    public String getAccount() {
        return account;
    }

    public String getPassword() {
        return password;
    }
}
