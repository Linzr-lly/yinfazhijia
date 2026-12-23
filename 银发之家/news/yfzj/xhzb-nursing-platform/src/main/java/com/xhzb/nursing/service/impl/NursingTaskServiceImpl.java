package com.xhzb.nursing.service.impl;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.hutool.core.collection.CollUtil;
import com.xhzb.common.core.domain.entity.SysUser;
import com.xhzb.common.exception.ServiceException;
import com.xhzb.common.utils.DateUtils;
import com.xhzb.common.utils.StringUtils;
import com.xhzb.nursing.domain.Elder;
import com.xhzb.nursing.domain.NursingTask;
import com.xhzb.nursing.domain.dto.NursingTaskCancelDto;
import com.xhzb.nursing.domain.dto.NursingTaskDoDto;
import com.xhzb.nursing.domain.dto.NursingTaskQueryDto;
import com.xhzb.nursing.domain.dto.NursingTaskUpdateTimeDto;
import com.xhzb.nursing.domain.vo.NursingTaskDetailVo;
import com.xhzb.nursing.domain.vo.NursingTaskVo;
import com.xhzb.nursing.mapper.ElderMapper;
import com.xhzb.nursing.mapper.NursingTaskMapper;
import com.xhzb.nursing.service.INursingTaskService;
import com.xhzb.nursing.util.IDCardUtils;
import com.xhzb.system.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 护理任务Service业务层处理
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Service
public class NursingTaskServiceImpl implements INursingTaskService
{
    @Autowired
    private NursingTaskMapper nursingTaskMapper;

    @Autowired
    private ElderMapper elderMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 查询护理任务列表，并补充护理员姓名
     *
     * @param query 查询参数
     * @return 护理任务集合
     */
    @Override
    public List<NursingTaskVo> selectNursingTaskList(NursingTaskQueryDto query)
    {
        List<NursingTaskVo> list = nursingTaskMapper.selectNursingTaskList(query);
        if (CollUtil.isNotEmpty(list))
        {
            // 缓存护理员姓名，避免同一护理员重复查询
            Map<Long, String> nameCache = new HashMap<>();
            for (NursingTaskVo vo : list)
            {
                vo.setNursingName(this.getNursingNames(vo.getNursingId(), nameCache));
            }
        }
        return list;
    }

    /**
     * 查询护理任务详情，并补充年龄、性别、护理员姓名、执行人
     *
     * @param id 护理任务ID
     * @return 护理任务详情
     */
    @Override
    public NursingTaskDetailVo selectNursingTaskDetailById(Long id)
    {
        NursingTaskDetailVo detail = nursingTaskMapper.selectNursingTaskDetailById(id);
        if (detail == null)
        {
            throw new ServiceException("护理任务不存在");
        }

        // 护理员姓名列表
        detail.setNursingName(this.getNursingNames(detail.getNursingId(), new HashMap<>()));

        // 从老人信息中补充年龄和性别
        Elder elder = elderMapper.selectById(detail.getElderId());
        if (elder != null)
        {
            detail.setAge(this.getAge(elder));
            if (elder.getSex() != null)
            {
                detail.setSex(elder.getSex() == 1L ? "男" : "女");
            }
        }

        // 执行人：根据 update_by 查询用户昵称
        if (StringUtils.isNotEmpty(detail.getUpdateBy()))
        {
            try
            {
                SysUser user = sysUserMapper.selectUserById(Long.valueOf(detail.getUpdateBy()));
                if (user != null)
                {
                    detail.setUpdater(user.getNickName());
                }
            }
            catch (NumberFormatException ignored)
            {
                // update_by 不是数字时不做处理
            }
        }
        return detail;
    }

    /**
     * 取消任务
     *
     * @param dto 取消参数
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelTask(NursingTaskCancelDto dto)
    {
        this.checkTaskExists(dto.getTaskId());

        NursingTask update = new NursingTask();
        update.setId(dto.getTaskId());
        update.setStatus(3);
        update.setCancelReason(dto.getReason());
        return nursingTaskMapper.updateById(update) > 0;
    }

    /**
     * 任务执行
     *
     * @param dto 执行参数
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean doTask(NursingTaskDoDto dto)
    {
        this.checkTaskExists(dto.getTaskId());

        NursingTask update = new NursingTask();
        update.setId(dto.getTaskId());
        update.setStatus(2);
        update.setMark(dto.getMark());
        update.setTaskImage(dto.getTaskImage());
        // 请求中的执行时间写入实际服务时间
        update.setRealServerTime(dto.getEstimatedServerTime() != null ? dto.getEstimatedServerTime() : DateUtils.getNowDate());
        return nursingTaskMapper.updateById(update) > 0;
    }

    /**
     * 任务改期
     *
     * @param dto 改期参数
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateTaskTime(NursingTaskUpdateTimeDto dto)
    {
        this.checkTaskExists(dto.getTaskId());

        NursingTask update = new NursingTask();
        update.setId(dto.getTaskId());
        update.setEstimatedServerTime(dto.getEstimatedServerTime());
        return nursingTaskMapper.updateById(update) > 0;
    }

    /**
     * 校验护理任务是否存在
     *
     * @param taskId 护理任务ID
     */
    private void checkTaskExists(Long taskId)
    {
        if (nursingTaskMapper.selectById(taskId) == null)
        {
            throw new ServiceException("护理任务不存在");
        }
    }

    /**
     * 根据护理员id字符串查询护理员姓名列表
     *
     * @param nursingIds 护理员id，多个用逗号分隔
     * @param nameCache  姓名缓存
     * @return 护理员姓名列表
     */
    private List<String> getNursingNames(String nursingIds, Map<Long, String> nameCache)
    {
        List<String> names = new ArrayList<>();
        if (StringUtils.isEmpty(nursingIds))
        {
            return names;
        }

        for (String idStr : nursingIds.split(","))
        {
            if (StringUtils.isEmpty(idStr.trim()))
            {
                continue;
            }
            try
            {
                Long userId = Long.valueOf(idStr.trim());
                String name = nameCache.computeIfAbsent(userId, this::selectNickName);
                if (StringUtils.isNotEmpty(name))
                {
                    names.add(name);
                }
            }
            catch (NumberFormatException ignored)
            {
                // 护理员id格式不正确时跳过
            }
        }
        return names;
    }

    /**
     * 查询用户昵称
     *
     * @param userId 用户id
     * @return 昵称
     */
    private String selectNickName(Long userId)
    {
        SysUser user = sysUserMapper.selectUserById(userId);
        return user == null ? null : user.getNickName();
    }

    /**
     * 根据身份证号或出生日期计算年龄
     *
     * @param elder 老人信息
     * @return 年龄
     */
    private Integer getAge(Elder elder)
    {
        if (StringUtils.isNotEmpty(elder.getIdCardNo()))
        {
            try
            {
                return IDCardUtils.getAgeByIdCard(elder.getIdCardNo());
            }
            catch (Exception ignored)
            {
                // 身份证号无效时尝试使用出生日期
            }
        }
        if (StringUtils.isNotEmpty(elder.getBirthday()) && elder.getBirthday().length() >= 10)
        {
            try
            {
                LocalDate birthday = LocalDate.parse(elder.getBirthday().substring(0, 10));
                return Period.between(birthday, LocalDate.now()).getYears();
            }
            catch (Exception ignored)
            {
                // 出生日期格式不正确时返回空
            }
        }
        return null;
    }
}
