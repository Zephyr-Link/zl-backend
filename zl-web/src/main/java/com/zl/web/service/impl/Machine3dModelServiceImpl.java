package com.zl.web.service.impl;

import com.zl.minio.api.CommonFileService;
import com.zl.model.entity.test.Machine3dModel;
import com.zl.web.mapper.Machine3dModelMapper;
import com.zl.web.service.Machine3dModelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class Machine3dModelServiceImpl implements Machine3dModelService {

    private final Machine3dModelMapper machine3dModelMapper;
    private final CommonFileService commonFileService;

    /**
     * 绑定模型入库：仅持久化固定文件路径，不再存储过期预签名
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindMachine3dModel(Long machineId, String fileMd5, String fileName, Long fileSize, String filePath) {
        // 先清空该设备原有绑定记录
        machine3dModelMapper.deleteByMachineId(machineId);

        Machine3dModel model = Machine3dModel.builder()
                .machineId(machineId)
                .fileMd5(fileMd5)
                .fileName(fileName)
                .fileSize(fileSize)
                .filePath(filePath)
                .build();
        model.setStatus(0);
        model.setCreateTime(LocalDateTime.now());
        model.setUpdateTime(LocalDateTime.now());
        // 如需操作人员可自行填充 createBy、updateBy
        machine3dModelMapper.insert(model);
        log.info("设备{}模型绑定入库完成，存储路径：{}", machineId, filePath);
    }

    @Override
    public Machine3dModel getByMachineId(Long machineId) {
        return machine3dModelMapper.selectByMachineId(machineId);
    }

    /**
     * 实时生成预览预签名URL
     * 修复历史BUG：按machineId查询，不再把设备ID当做主键ID查询
     * 直接读取库内已存完整路径，杜绝二次拼接路径导致404
     */
    @Override
    public String getFreshPreviewUrl(Long machineId) {
        // 必须按设备ID查询，不是主键ID
        Machine3dModel model = machine3dModelMapper.selectByMachineId(machineId);
        if (model == null) {
            log.warn("设备{}未绑定3D模型", machineId);
            return null;
        }
        String filePath = model.getFilePath();
        if (filePath == null || filePath.isBlank()) {
            log.error("设备{}绑定文件路径为空", machineId);
            return null;
        }
        return commonFileService.generatePresignedDownloadUrl(filePath);
    }
}