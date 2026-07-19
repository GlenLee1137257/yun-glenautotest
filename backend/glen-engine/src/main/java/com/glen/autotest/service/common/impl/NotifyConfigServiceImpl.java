package com.glen.autotest.service.common.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import com.glen.autotest.dto.common.NotifyConfigDTO;
import com.glen.autotest.mapper.NotifyConfigMapper;
import com.glen.autotest.mapper.ProjectMapper;
import com.glen.autotest.model.NotifyConfigDO;
import com.glen.autotest.model.ProjectDO;
import com.glen.autotest.req.common.NotifyConfigSaveReq;
import com.glen.autotest.service.common.NotifyConfigService;
import com.glen.autotest.util.SpringBeanUtil;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 消息通知配置
 */
@Service
@Slf4j
public class NotifyConfigServiceImpl implements NotifyConfigService {

    public static final String CHANNEL_FEISHU = "FEISHU";

    @Resource
    private NotifyConfigMapper notifyConfigMapper;

    @Resource
    private ProjectMapper projectMapper;

    @Override
    public NotifyConfigDTO get(Long projectId, String channel) {
        String resolvedChannel = resolveChannel(channel);
        LambdaQueryWrapper<NotifyConfigDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(NotifyConfigDO::getProjectId, projectId)
                .eq(NotifyConfigDO::getChannel, resolvedChannel)
                .last("limit 1");
        NotifyConfigDO configDO = notifyConfigMapper.selectOne(queryWrapper);
        if (configDO == null) {
            NotifyConfigDTO empty = new NotifyConfigDTO();
            empty.setProjectId(projectId);
            empty.setChannel(resolvedChannel);
            empty.setEnabled(0);
            empty.setWebhook("");
            return empty;
        }
        return SpringBeanUtil.copyProperties(configDO, NotifyConfigDTO.class);
    }

    @Override
    public int save(NotifyConfigSaveReq req) {
        if (req.getProjectId() == null) {
            throw new IllegalArgumentException("projectId 不能为空");
        }
        ProjectDO projectDO = projectMapper.selectById(req.getProjectId());
        if (projectDO == null) {
            throw new IllegalArgumentException("项目不存在");
        }

        String channel = resolveChannel(req.getChannel());
        Integer enabled = req.getEnabled() != null && req.getEnabled() == 1 ? 1 : 0;
        String webhook = req.getWebhook() == null ? "" : req.getWebhook().trim();

        if (enabled == 1 && !StringUtils.hasText(webhook)) {
            throw new IllegalArgumentException("启用通知时必须填写 Webhook 地址");
        }

        LambdaQueryWrapper<NotifyConfigDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(NotifyConfigDO::getProjectId, req.getProjectId())
                .eq(NotifyConfigDO::getChannel, channel)
                .last("limit 1");
        NotifyConfigDO existing = notifyConfigMapper.selectOne(queryWrapper);

        if (existing == null) {
            NotifyConfigDO insert = new NotifyConfigDO();
            insert.setProjectId(req.getProjectId());
            insert.setChannel(channel);
            insert.setEnabled(enabled);
            insert.setWebhook(webhook);
            return notifyConfigMapper.insert(insert);
        }

        existing.setEnabled(enabled);
        existing.setWebhook(webhook);
        return notifyConfigMapper.updateById(existing);
    }

    private String resolveChannel(String channel) {
        if (!StringUtils.hasText(channel)) {
            return CHANNEL_FEISHU;
        }
        return channel.trim().toUpperCase();
    }
}
