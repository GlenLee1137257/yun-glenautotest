package com.glen.autotest.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import com.glen.autotest.controller.req.*;
import com.glen.autotest.dto.AccountDTO;
import com.glen.autotest.dto.RoleDTO;
import com.glen.autotest.mapper.AccountRoleMapper;
import com.glen.autotest.mapper.RoleMapper;
import com.glen.autotest.mapper.RolePermissionMapper;
import com.glen.autotest.mapper.SocialAccountMapper;
import com.glen.autotest.model.AccountRoleDO;
import com.glen.autotest.model.RoleDO;
import com.glen.autotest.model.RolePermissionDO;
import com.glen.autotest.model.SocialAccountDO;
import com.glen.autotest.service.RoleService;
import com.glen.autotest.util.SpringBeanUtil;
import org.springframework.stereotype.Service;

import java.util.List;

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
public class RoleServiceImpl implements RoleService {

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private RolePermissionMapper rolePermissionMapper;

    @Resource
    private AccountRoleMapper accountRoleMapper;

    @Resource
    private SocialAccountMapper socialAccountMapper;


    @Override
    public int addPermission(RoleAddPermissionReq req) {
        LambdaQueryWrapper<RolePermissionDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RolePermissionDO::getRoleId, req.getRoleId())
                .eq(RolePermissionDO::getPermissionId, req.getPermissionId());

        Long selectCount = rolePermissionMapper.selectCount(queryWrapper);
        if(selectCount == 0){
            RolePermissionDO rolePermissionDO = new RolePermissionDO();
            rolePermissionDO.setRoleId(req.getRoleId());
            rolePermissionDO.setPermissionId(req.getPermissionId());
            return rolePermissionMapper.insert(rolePermissionDO);
        }
        return 0;
    }

    @Override
    public int delPermission(RoleDelPermissionReq req) {
        LambdaQueryWrapper<RolePermissionDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RolePermissionDO::getRoleId, req.getRoleId())
                .eq(RolePermissionDO::getPermissionId, req.getPermissionId());
        return rolePermissionMapper.delete(queryWrapper);
    }

    @Override
    public int addRoleByAccountId(AccountRoleAddReq req) {
        //先查询有没有个角色
        LambdaQueryWrapper<AccountRoleDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AccountRoleDO::getAccountId, req.getAccountId())
                .eq(AccountRoleDO::getRoleId, req.getRoleId());
        if(accountRoleMapper.selectCount(queryWrapper) == 0){
            AccountRoleDO accountRoleDO = new AccountRoleDO();
            accountRoleDO.setAccountId(req.getAccountId());
            accountRoleDO.setRoleId(req.getRoleId());
            return accountRoleMapper.insert(accountRoleDO);
        }
        return 0;
    }

    @Override
    public int delRoleByAccountId(AccountRoleDelReq req) {
        LambdaQueryWrapper<AccountRoleDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AccountRoleDO::getAccountId, req.getAccountId())
                .eq(AccountRoleDO::getRoleId, req.getRoleId());
        return accountRoleMapper.delete(queryWrapper);
    }

    @Override
    public List<RoleDTO> list() {

        List<RoleDTO> list = roleMapper.listRoleWithPermission();

        return list;
    }

    @Override
    public int addRole(RoleAddReq addReq) {
        RoleDO roleDO = SpringBeanUtil.copyProperties(addReq, RoleDO.class);
        return roleMapper.insert(roleDO);
    }

    @Override
    public int deleteRole(Long id) {
        int rows = roleMapper.deleteById(id);
        if(rows>0){
            accountRoleMapper.delete(new LambdaQueryWrapper<AccountRoleDO>().eq(AccountRoleDO::getRoleId,id));
            rolePermissionMapper.delete(new LambdaQueryWrapper<RolePermissionDO>().eq(RolePermissionDO::getRoleId,id));
        }
        return rows;
    }

    @Override
    public AccountDTO getAccountWithRoleByAccountId(Long accountId) {
        AccountDTO accountDTO = roleMapper.findAccountWithRoleAndPermission(accountId);
        if (accountDTO != null) {
            fillSocialIdentifier(accountDTO, accountId);
        }
        return accountDTO;
    }

    /**
     * 填充 social_account.identifier / identityType
     */
    private void fillSocialIdentifier(AccountDTO accountDTO, Long accountId) {
        LambdaQueryWrapper<SocialAccountDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SocialAccountDO::getAccountId, accountId).last("limit 1");
        SocialAccountDO socialAccountDO = socialAccountMapper.selectOne(queryWrapper);
        if (socialAccountDO != null) {
            accountDTO.setIdentifier(socialAccountDO.getIdentifier());
            accountDTO.setAccount(socialAccountDO.getIdentifier());
            accountDTO.setIdentityType(socialAccountDO.getIdentityType());
        }
    }
}
