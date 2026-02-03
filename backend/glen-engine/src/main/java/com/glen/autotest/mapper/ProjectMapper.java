package com.glen.autotest.mapper;

import com.glen.autotest.model.ProjectDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author 小滴课堂-二当家小D,
 * @since 2023-12-22
 */
public interface ProjectMapper extends BaseMapper<ProjectDO> {

    /**
     * 根据账号ID获取账号用户名（跨库查询）
     * @param accountId 账号ID
     * @return 账号用户名
     */
    @Select("SELECT username FROM glen_account.account WHERE id = #{accountId}")
    String getAccountUsernameById(Long accountId);

    /**
     * 批量获取账号用户名（跨库查询）- 优化N+1查询问题
     * @param accountIds 账号ID集合
     * @return Map<账号ID, 用户名>
     */
    @Select("<script>" +
            "SELECT id, username FROM glen_account.account WHERE id IN " +
            "<foreach item='id' collection='accountIds' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    List<Map<String, Object>> getAccountUsernamesByIds(@Param("accountIds") Set<Long> accountIds);
}
