package com.zl.web.mapper;


import com.zl.model.entity.test.Machine3dModel;
import org.apache.ibatis.annotations.Param;

public interface Machine3dModelMapper {

    /**
     * 根据设备ID查询3D模型
     */
    Machine3dModel selectByMachineId(@Param("machineId") Long machineId);

    /**
     * 根据设备ID删除旧模型（覆盖上传用）
     */
    int deleteByMachineId(@Param("machineId") Long machineId);

    /**
     * 新增模型记录
     */
    int insert(Machine3dModel record);

    /**
     * 更新模型信息
     */
    int updateById(Machine3dModel record);

}