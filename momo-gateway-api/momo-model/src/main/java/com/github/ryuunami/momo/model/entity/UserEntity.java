package com.github.ryuunami.momo.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;


/**
 * 用户表
 */
@Getter
@Setter
@Entity
@Table(name = "auth_user")
@EntityListeners(AuditingEntityListener.class)
public class UserEntity {
    // 用户ID
    @Id
    @Size(max = 50)
    @Column(name = "user_id", nullable = false, length = 50)
    private String userId;

    // 用户名称
    @Size(max = 200)
    @NotNull
    @Column(name = "user_name", nullable = false, length = 200)
    private String userName;

    // 登录ID
    @Size(max = 100)
    @NotNull
    @Column(name = "login_id", nullable = false, length = 100)
    private String loginId;

    // 登录密码
    @Size(max = 200)
    @NotNull
    @Column(name = "password", nullable = false, length = 200)
    private String password;

    // 机构ID
    @Size(max = 50)
    @NotNull
    @Column(name = "org_id", nullable = false, length = 50)
    private String orgId;

    // 排序号
    @Column(name = "order_num")
    private Integer orderNum;

    // 手机号
    @Size(max = 50)
    @Column(name = "mobile", length = 50)
    private String mobile;

    // 邮箱
    @Size(max = 100)
    @Column(name = "email", length = 100)
    private String email;

    // 电话
    @Size(max = 50)
    @Column(name = "phone", length = 50)
    private String phone;

    // 头像
    @Size(max = 100)
    @Column(name = "avatar", length = 100)
    private String avatar;

    // 密码修改时间
    @Column(name = "password_modify_time")
    private LocalDateTime passwordModifyTime;

    // 是否启用
    @Size(max = 1)
    @Column(name = "enable", length = 1)
    private String enable;

    // 创建时间
    @CreatedDate
    @Column(name = "create_time")
    private LocalDateTime createTime;

    // 更新时间
    @LastModifiedDate
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    // 操作人
    @Size(max = 50)
    @Column(name = "operate_user", length = 50)
    private String operateUser;

}