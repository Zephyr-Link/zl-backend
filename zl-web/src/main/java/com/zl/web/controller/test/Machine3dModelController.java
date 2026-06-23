package com.zl.web.controller.test;

import com.zl.common.result.Result;
import com.zl.minio.api.CommonFileService;
import com.zl.model.entity.test.Machine3dModel;
import com.zl.web.service.Machine3dModelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/web/machine/3d")
@RequiredArgsConstructor
@Tag(name = "设备3D模型管理接口")
public class Machine3dModelController {

    private final Machine3dModelService machine3dModelService;
    private final CommonFileService commonFileService;

    /**
     * 分片合并完成后调用：绑定3D模型到设备
     * 仅入库永久文件路径，不存储过期临时预签名URL
     */
    @PostMapping("/bind")
    @Operation(summary = "绑定模型信息入库")
    public Result<Void> bind3dModel(
            @RequestParam Long machineId,
            @RequestParam String fileMd5,
            @RequestParam String fileName,
            @RequestParam Long fileSize) {
        // 基础参数校验
        if (!StringUtils.hasText(fileMd5) || !StringUtils.hasText(fileName) || machineId == null) {
            return Result.fail("参数不能为空");
        }
        // 截取文件后缀
        String ext = fileName.substring(fileName.lastIndexOf("."));
        String filePath = getFilePathByMd5(fileMd5, ext);
// 新增打印日志，重启后控制台能看到路径到底生成成啥样
        log.info("【路径生成调试】fileMd5={}, 生成filePath={}", fileMd5, filePath);

        machine3dModelService.bindMachine3dModel(machineId, fileMd5, fileName, fileSize, filePath);
        return Result.success();
    }

    /**
     * 查询设备3D模型详情
     */
    @GetMapping("/info/{machineId}")
    @Operation(summary = "获取设备3D模型信息")
    public Result<Machine3dModel> getModelInfo(@PathVariable Long machineId) {
        if (machineId == null) {
            return Result.fail("设备ID不能为空");
        }
        return Result.success(machine3dModelService.getByMachineId(machineId));
    }

    /**
     * 获取实时有效预览预签名地址
     * 每次请求动态生成临时URL，规避预签名过期问题
     */
    @GetMapping("/previewUrl/{machineId}")
    @Operation(summary = "获取3D模型在线预览临时地址")
    public Result<String> getPreviewUrl(@PathVariable Long machineId) {
        if (machineId == null) {
            return Result.fail("设备ID不能为空");
        }
        String url = machine3dModelService.getFreshPreviewUrl(machineId);
        if (url == null) {
            return Result.fail("该设备未上传3D构件GLB文件");
        }
        log.info("设备{}生成预览预签名地址：{}", machineId, url);
        return Result.success(url);
    }

    /**
     * MD5分层路径算法：a/f/md5/md5.glb
     * @param fileMd5 文件MD5
     * @param fileExt 文件后缀 .glb
     * @return MinIO完整对象路径
     */
    private String getFilePathByMd5(String fileMd5, String fileExt) {
        return fileMd5.substring(0, 1) + "/"
                + fileMd5.substring(1, 2) + "/"
                + fileMd5 + "/"
                + fileMd5 + fileExt;
    }
}