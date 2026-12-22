package com.xhzb.test;

import com.xhzb.common.utils.SecurityUtils;
import org.springframework.util.DigestUtils;

public class PswdTest {

    public static void main(String[] args) {
        //md5加密
        String p1 = DigestUtils.md5DigestAsHex("123456".getBytes());
        String p2 = DigestUtils.md5DigestAsHex("123456".getBytes());
        System.out.println(p1);
        System.out.println(p2);

        //Bcrypt加密
        String p3 = SecurityUtils.encryptPassword("123456");
        String p4 = SecurityUtils.encryptPassword("123456");
        System.out.println(p3);
        System.out.println(p4);
        //验证秘钥是否正确
        boolean matches = SecurityUtils.matchesPassword("123456", p3);
        System.out.println(matches);

    }
}