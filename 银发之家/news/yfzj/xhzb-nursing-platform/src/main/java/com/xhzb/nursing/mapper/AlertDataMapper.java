package com.xhzb.nursing.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xhzb.nursing.domain.AlertData;
import com.xhzb.nursing.domain.dto.AlertDataQueryDto;
import org.apache.ibatis.annotations.Mapper;

/**
 * 报警数据Mapper接口
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Mapper
public interface AlertDataMapper extends BaseMapper<AlertData>
{
    /**
     * 查询报警数据列表
     *
     * @param query 查询参数
     * @return 报警数据集合
     */
    List<AlertData> selectAlertDataList(AlertDataQueryDto query);
}
