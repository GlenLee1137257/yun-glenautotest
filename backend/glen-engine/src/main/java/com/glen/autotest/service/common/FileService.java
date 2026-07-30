package com.glen.autotest.service.common;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    /**
     * 文件上传接口
     * @param file
     * @return
     */
    String upload(MultipartFile file);

    /**
     * 同步上传（录屏等需要立刻可用的文件）
     */
    String uploadSync(MultipartFile file);

    /**
     * 获取对象的临时访问url，有效期1分钟，也可以当参数传入
     * @param remoteFilePath
     * @return
     */
    String getTempAccessFileUrl(String remoteFilePath);


    /**
     * 读取远程文件下载到本地的临时文件
     * @param remoteFilePath
     * @return
     */
    String copyRemoteFileToLocalTempFile(String remoteFilePath);

    /**
     * 将 MinIO 对象写入 HTTP 响应（供浏览器 video/img 同源播放，避免 localhost 临时链）
     */
    void writeObjectToResponse(String remoteFilePath, jakarta.servlet.http.HttpServletRequest request,
                               jakarta.servlet.http.HttpServletResponse response);

}
