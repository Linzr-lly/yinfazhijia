package com.xhzb.nursing.service;

import java.util.List;
import com.xhzb.nursing.domain.AlertRule;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 报警规则名Service接口
 * 
 * @author ruoyi
 * @date 2026-11-17
 */
public interface IAlertRuleService extends IService<AlertRule>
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
     * 批量删除报警规则名
     * 
     * @param ids 需要删除的报警规则名主键集合
     * @return 结果
     */
    public int deleteAlertRuleByIds(Long[] ids);

    /**
     * 删除报警规则名信息
     * 
     * @param id 报警规则名主键
     * @return 结果
     */
    public int deleteAlertRuleById(Long id);

    void alertFilter();
}
