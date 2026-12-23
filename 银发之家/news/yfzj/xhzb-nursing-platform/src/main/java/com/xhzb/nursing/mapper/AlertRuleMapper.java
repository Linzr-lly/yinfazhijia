package com.xhzb.nursing.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xhzb.nursing.domain.AlertRule;
import org.apache.ibatis.annotations.Select;

/**
 * 报警规则名Mapper接口
 * 
 * @author ruoyi
 * @date 2026-11-17
 */
@Mapper
public interface AlertRuleMapper extends BaseMapper<AlertRule>
{
    /**
     * 查询报警规则名
     * 
     * @param id 报警规则名主键
     * @return 报警规则名
     */
    public AlertRule selectAlertRuleById(Long id);

    /**
     * 查询报警规则名列表
     * 
     * @param alertRule 报警规则名
     * @return 报警规则名集合
     */
    public List<AlertRule> selectAlertRuleList(AlertRule alertRule);

    /**
     * 新增报警规则名
     * 
     * @param alertRule 报警规则名
     * @return 结果
     */
    public int insertAlertRule(AlertRule alertRule);

    /**
     * 修改报警规则名
     * 
     * @param alertRule 报警规则名
     * @return 结果
     */
    public int updateAlertRule(AlertRule alertRule);

    /**
     * 删除报警规则名
     * 
     * @param id 报警规则名主键
     * @return 结果
     */
    public int deleteAlertRuleById(Long id);

    /**
     * 批量删除报警规则名
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteAlertRuleByIds(Long[] ids);
    @Select("select nursing_id from nursing_elder where elder_id = #{elderId}")
    List<Long> selectNursingIdByElderId(String elderId);

    @Select("select ne.nursing_id from nursing_elder ne left join elder e on ne.elder_id = e.id left join bed b on e.bed_id = b.id where b.id = #{bedId}")
    List<Long> selectNursingIdByBedId(String bedId);
}
