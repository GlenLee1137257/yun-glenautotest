package com.glen.autotest.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 
 * </p>
 *
 * @author 小滴课堂-二当家小D,
 * @since 2024-03-18
 */
@Getter
@Setter
public class AccountDTO implements Serializable {


    private Long id;

    private String username;

    /**
     * 登录账号唯一标识，来自 social_account.identifier
     */
    private String identifier;

    /**
     * 登录类型：phone,mail 等，来自 social_account.identity_type
     */
    private String identityType;

    /**
     * 账号（与 identifier 同义，兼容前端「账号」列）
     */
    private String account;

    private Boolean isDisabled;

    private Date gmtCreate;

    private Date gmtModified;

    private List<RoleDTO> roleList;
}
