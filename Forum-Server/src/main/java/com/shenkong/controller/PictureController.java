package com.shenkong.controller;

import com.shenkong.service.PostPictureService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 图片上传控制器（纯自定义风格，无特殊依赖）
 */
@RestController
@RequestMapping("/picture")
public class PictureController {

    @Autowired
    private PostPictureService postPictureService;

    /**
     * 上传单张图片
     */
    @PostMapping("/upload")
    public Result<Integer> uploadPicture(@RequestParam("file") MultipartFile file) {
        return postPictureService.uploadPicture(file);
    }

    /**
     * 批量上传图片
     */
    @PostMapping("/batchUpload")
    public Result<List<Integer>> batchUploadPicture(@RequestParam("files") List<MultipartFile> files) {
        return postPictureService.batchUploadPicture(files);
    }
}