package com.zl.web.service;


import com.zl.model.entity.test.Machine3dModel;

public interface Machine3dModelService {

    /**
     * 绑定设备3D模型（覆盖旧模型）
     * @param machineId 设备ID
     * @param fileMd5 文件MD5
     * @param fileName 原始文件名
     * @param fileSize 文件大小
     * @param filePath MinIO内部路径
     */
    // 原方法删掉previewUrl入参
    void bindMachine3dModel(Long machineId, String fileMd5, String fileName, Long fileSize, String filePath);
    /**
     * 根据设备ID获取3D模型
     */
    Machine3dModel getByMachineId(Long machineId);

    /**
     * 刷新获取最新预览预签名URL（防止过期）
     */
    String getFreshPreviewUrl(Long machineId);
}