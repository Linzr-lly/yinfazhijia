package com.xhzb.nursing.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xhzb.nursing.domain.NursingTask;
import com.xhzb.nursing.domain.dto.NursingTaskQueryDto;
import com.xhzb.nursing.domain.vo.NursingTaskDetailVo;
import com.xhzb.nursing.domain.vo.NursingTaskVo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 护理任务Mapper接口
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Mapper
public interface NursingTaskMapper extends BaseMapper<NursingTask>
{
    /**
     * 查询护理任务列表
     *
     * @param query 查询参数
     * @return 护理任务集合
     */
    List<NursingTaskVo> selectNursingTaskList(NursingTaskQueryDto query);

    /**
     * 查询护理任务详情
     *
     * @param id 护理任务ID
     * @return 护理任务详情
     */
    NursingTaskDetailVo selectNursingTaskDetailById(Long id);
}
