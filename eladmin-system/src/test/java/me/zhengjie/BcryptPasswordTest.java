package me.zhengjie;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 用于验证/生成 BCrypt 密码哈希（对应 sys_user.password）。
 */
public class BcryptPasswordTest {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    @Test
    void shouldMatchDefaultAdminPasswordFromSql() {
        // eladmin/sql/eladmin.sql 里 admin 用户的 password
        String adminHash = "$2a$10$Egp1/gvFlt7zhlXVfEFw4OfWQCGPw0ClmMcc6FjTnvXNRVf9zdMRa";

        // 项目默认密码（创建用户/重置密码逻辑里也是 123456）
        Assertions.assertTrue(encoder.matches("123456", adminHash));

        // 常见误填：admin123
        Assertions.assertFalse(encoder.matches("admin123", adminHash));
    }

    @Test
    void shouldGenerateHashForAdmin123() {
        // 生成新哈希（每次结果都不一样是正常的，因为 bcrypt 自带 salt）
        String newHash = encoder.encode("admin123");
        System.out.println("BCrypt hash for admin123 = " + newHash);

        Assertions.assertTrue(encoder.matches("admin123", newHash));
    }
}


