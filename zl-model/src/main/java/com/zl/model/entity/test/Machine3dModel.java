package com.zl.model.entity.test;
import com.zl.model.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 设备3D模型实体
 * @Auther: GuihaoLv
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Machine3dModel extends BaseEntity {

    /**
     * 关联设备主键id
     */
    private Long machineId;

    /**
     * glb文件整体MD5（分片上传标识）
     */
    private String fileMd5;

    /**
     * 原始文件名
     */
    private String fileName;

    /**
     * 文件大小 字节
     */
    private Long fileSize;

    /**
     * MinIO存储对象路径
     */
    private String filePath;

    /**
     * 预签名预览地址
     */
    private String previewUrl;
}