package com.glen.autotest.service.impl;

import cn.dev33.satoken.secure.SaSecureUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import com.glen.autotest.controller.req.*;
import com.glen.autotest.dto.AccountDTO;
import com.glen.autotest.exception.BizException;
import com.glen.autotest.mapper.AccountMapper;
import com.glen.autotest.mapper.AccountRoleMapper;
import com.glen.autotest.mapper.RoleMapper;
import com.glen.autotest.mapper.SocialAccountMapper;
import com.glen.autotest.model.AccountDO;
import com.glen.autotest.model.AccountRoleDO;
import com.glen.autotest.model.RoleDO;
import com.glen.autotest.model.SocialAccountDO;
import com.glen.autotest.service.AccountService;
import com.glen.autotest.util.SpringBeanUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Glen AutoTest Platform
 *
 * @Description
 * @Author Glen Team
 * @Remark Glen AutoTest Platform
 * @Version 1.0
 **/
@Service
@Slf4j
public class AccountServiceImpl implements AccountService {

    private static final String DEFAULT_REGISTER_ROLE_CODE = "ROLE_TESTER";

    @Resource
    private AccountMapper accountMapper;

    @Resource
    private SocialAccountMapper socialAccountMapper;

    @Resource
    private AccountRoleMapper accountRoleMapper;

    @Resource
    private RoleMapper roleMapper;

    @Override
    public Map<String, Object> page(AccountPageReq req) {
        LambdaQueryWrapper<AccountDO> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(req.getUsername())) {
            List<Long> accountIdsByIdentifier = findAccountIdsByIdentifier(req.getUsername());
            queryWrapper.and(w -> {
                w.like(AccountDO::getUsername, req.getUsername());
                if (!accountIdsByIdentifier.isEmpty()) {
                    w.or().in(AccountDO::getId, accountIdsByIdentifier);
                }
            });
        }
        queryWrapper.orderByDesc(AccountDO::getId);
        Page<AccountDO> page = new Page<>(req.getPage(), req.getSize());
        Page<AccountDO> accountDOPage = accountMapper.selectPage(page, queryWrapper);

        //获取分页信息
        List<AccountDO> accountDOList = accountDOPage.getRecords();
        List<AccountDTO> accountDTOList = SpringBeanUtil.copyProperties(accountDOList, AccountDTO.class);
        fillSocialIdentifier(accountDTOList);
        Map<String,Object> pageInfo = new HashMap<>(3);
        pageInfo.put("total_record",accountDOPage.getTotal());
        pageInfo.put("total_page",accountDOPage.getPages());
        pageInfo.put("current_data",accountDTOList);
        return pageInfo;
    }

    /**
     * 根据 identifier 模糊查询关联的 account_id
     */
    private List<Long> findAccountIdsByIdentifier(String keyword) {
        LambdaQueryWrapper<SocialAccountDO> socialWrapper = new LambdaQueryWrapper<>();
        socialWrapper.like(SocialAccountDO::getIdentifier, keyword)
                .select(SocialAccountDO::getAccountId);
        return socialAccountMapper.selectList(socialWrapper).stream()
                .map(SocialAccountDO::getAccountId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 批量填充 social_account.identifier
     */
    private void fillSocialIdentifier(List<AccountDTO> accountDTOList) {
        if (accountDTOList == null || accountDTOList.isEmpty()) {
            return;
        }
        List<Long> accountIds = accountDTOList.stream()
                .map(AccountDTO::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (accountIds.isEmpty()) {
            return;
        }
        LambdaQueryWrapper<SocialAccountDO> socialWrapper = new LambdaQueryWrapper<>();
        socialWrapper.in(SocialAccountDO::getAccountId, accountIds);
        List<SocialAccountDO> socialAccountList = socialAccountMapper.selectList(socialWrapper);
        Map<Long, SocialAccountDO> identifierMap = socialAccountList.stream()
                .filter(s -> s.getAccountId() != null)
                .collect(Collectors.toMap(SocialAccountDO::getAccountId, s -> s, (a, b) -> a));
        for (AccountDTO accountDTO : accountDTOList) {
            SocialAccountDO social = identifierMap.get(accountDTO.getId());
            if (social != null) {
                accountDTO.setIdentifier(social.getIdentifier());
                accountDTO.setAccount(social.getIdentifier());
                accountDTO.setIdentityType(social.getIdentityType());
            }
        }
    }

    @Override
    public int del(AccountDelReq req) {
        int rows = accountMapper.deleteById(req.getId());
        if(rows>0){
            LambdaQueryWrapper<SocialAccountDO> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SocialAccountDO::getAccountId, req.getId());
            socialAccountMapper.delete(queryWrapper);
        }
        return rows;
    }

    @Override
    public int updateAccountStatus(AccountUpdateReq req) {
        if (req == null || req.getId() == null || req.getIsDisabled() == null) {
            throw new BizException(-1, "账号状态参数不完整");
        }
        AccountDO accountDO = new AccountDO();
        accountDO.setId(req.getId());
        accountDO.setIsDisabled(req.getIsDisabled());
        return accountMapper.updateById(accountDO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int register(AccountRegisterReq req) {
        if (req == null || StringUtils.isBlank(req.getIdentifier()) || StringUtils.isBlank(req.getCredential())) {
            throw new BizException(-1, "账号和密码不能为空");
        }
        //先查询账号子表有没记录，没记录才插入主账号，然后再插入子表，这边不考虑并发，不加锁
        LambdaQueryWrapper<SocialAccountDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SocialAccountDO::getIdentifier, req.getIdentifier());
        queryWrapper.eq(SocialAccountDO::getIdentityType, req.getIdentityType()).last("limit 1");
        SocialAccountDO dbSocialAccountDO = socialAccountMapper.selectOne(queryWrapper);
        if (dbSocialAccountDO != null) {
            log.warn("账号唯一标识已经存在: {}", req.getIdentifier());
            throw new BizException(-1, "该账号已注册");
        }

        String username = StringUtils.isNotBlank(req.getUsername()) ? req.getUsername().trim() : req.getIdentifier().trim();
        LambdaQueryWrapper<AccountDO> usernameWrapper = new LambdaQueryWrapper<>();
        usernameWrapper.eq(AccountDO::getUsername, username).last("limit 1");
        if (accountMapper.selectOne(usernameWrapper) != null) {
            throw new BizException(-1, "用户名已存在");
        }

        //创建主账号（默认启用，可直接登录）
        AccountDO accountDO = new AccountDO();
        accountDO.setUsername(username);
        accountDO.setIsDisabled(false);
        accountMapper.insert(accountDO);

        //创建子账号
        SocialAccountDO socialAccountDO = new SocialAccountDO();
        socialAccountDO.setAccountId(accountDO.getId());
        socialAccountDO.setCredential(SaSecureUtil.md5(req.getCredential()));
        socialAccountDO.setIdentifier(req.getIdentifier().trim());
        socialAccountDO.setIdentityType(req.getIdentityType());
        int rows = socialAccountMapper.insert(socialAccountDO);
        if (rows <= 0) {
            throw new BizException(-1, "注册失败，请稍后重试");
        }

        // 分配默认角色，避免登录后无菜单权限
        assignDefaultRole(accountDO.getId());
        return rows;
    }

    /**
     * 为新注册账号分配默认角色（测试工程师）
     */
    private void assignDefaultRole(Long accountId) {
        LambdaQueryWrapper<RoleDO> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(RoleDO::getCode, DEFAULT_REGISTER_ROLE_CODE).last("limit 1");
        RoleDO defaultRole = roleMapper.selectOne(roleWrapper);
        if (defaultRole == null) {
            log.warn("默认角色不存在: code={}, accountId={}", DEFAULT_REGISTER_ROLE_CODE, accountId);
            return;
        }
        AccountRoleDO accountRoleDO = new AccountRoleDO();
        accountRoleDO.setAccountId(accountId);
        accountRoleDO.setRoleId(defaultRole.getId());
        accountRoleMapper.insert(accountRoleDO);
    }

    /**
     * 查询子账号表，然后查询主表（判断账号是否冻结）
     * @param req
     * @return
     */
    @Override
    public AccountDTO login(AccountLoginReq req) {
        String identityType = StringUtils.isNotBlank(req.getIdentityType()) ? req.getIdentityType() : "mail";
        log.info("登录请求: identifier={}, identityType={}", req.getIdentifier(), identityType);
        
        String md5Credential = SaSecureUtil.md5(req.getCredential());
        log.debug("密码MD5: {}", md5Credential);
        
        // 先使用请求的identityType查询
        SocialAccountDO socialAccountDO = findSocialAccount(req.getIdentifier(), identityType, md5Credential);
        
        // 如果没找到，且identityType不是mail，则尝试用mail查询
        if(socialAccountDO == null && !"mail".equals(identityType)){
            log.info("使用{}类型未找到，尝试使用mail类型查询", identityType);
            socialAccountDO = findSocialAccount(req.getIdentifier(), "mail", md5Credential);
        }
        
        if(socialAccountDO != null){
            log.info("找到登录凭证: accountId={}", socialAccountDO.getAccountId());
            //查询主账号表
            AccountDO accountDO = accountMapper.selectById(socialAccountDO.getAccountId());
            if (accountDO == null) {
                log.warn("账号不存在: accountId={}", socialAccountDO.getAccountId());
                return null;
            }
            if (Boolean.TRUE.equals(accountDO.getIsDisabled())) {
                log.warn("账号已禁用: accountId={}, username={}", accountDO.getId(), accountDO.getUsername());
                throw new BizException(-1, "账号已禁用，请联系管理员激活");
            }
            log.info("登录成功: accountId={}, username={}", accountDO.getId(), accountDO.getUsername());
            return SpringBeanUtil.copyProperties(accountDO, AccountDTO.class);
        } else {
            log.warn("未找到登录凭证: identifier={}", req.getIdentifier());
        }
        return null;
    }
    
    /**
     * 查找登录凭证
     */
    private SocialAccountDO findSocialAccount(String identifier, String identityType, String md5Credential){
        LambdaQueryWrapper<SocialAccountDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SocialAccountDO::getIdentifier, identifier);
        queryWrapper.eq(SocialAccountDO::getIdentityType, identityType);
        queryWrapper.eq(SocialAccountDO::getCredential, md5Credential).last("limit 1");
        return socialAccountMapper.selectOne(queryWrapper);
    }

    @Override
    public int updatePassword(Long accountId, AccountUpdatePasswordReq req) {
        if (req == null || StringUtils.isBlank(req.getOldCredential()) || StringUtils.isBlank(req.getNewCredential())) {
            return 0;
        }
        LambdaQueryWrapper<SocialAccountDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SocialAccountDO::getAccountId, accountId).last("limit 1");
        SocialAccountDO socialAccountDO = socialAccountMapper.selectOne(queryWrapper);
        if (socialAccountDO == null) {
            return -2;
        }
        String oldMd5 = SaSecureUtil.md5(req.getOldCredential());
        if (!oldMd5.equals(socialAccountDO.getCredential())) {
            return -1;
        }
        socialAccountDO.setCredential(SaSecureUtil.md5(req.getNewCredential()));
        return socialAccountMapper.updateById(socialAccountDO);
    }
}
