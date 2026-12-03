package com.example.fusionsystem.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;

import com.example.fusionsystem.common.Constants;
import com.example.fusionsystem.common.Result;
import com.example.fusionsystem.enity.Account;
import com.example.fusionsystem.service.IAdminService;
import com.example.fusionsystem.service.ISellerService;
import com.example.fusionsystem.service.IUserService;
import com.example.fusionsystem.utils.TokenUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.file.Paths;

@RestController
@RequestMapping("/web")
public class WebController {

    @Value("${upload.path}")
    private String uploadPath;

    @Resource
    private IUserService userService;
    @Resource
    private ISellerService sellerService;
    @Resource
    private IAdminService adminService;

    /* 登录 */
    @PostMapping("/login")
    public Result login(@RequestBody Account account) {
        /* 进行判空，若起那段有少发的内容则告诉前端，并不执行操作 */
        if (StrUtil.isEmpty(account.getUsername()) || StrUtil.isEmpty(account.getPassword())) {
            return Result.error("605", "用户名或密码不能为空");
        }

        switch (account.getRole()) {
            case ROLE_USER:
                account = userService.login(account);
                break;
            case ROLE_ADMIN:
                account = adminService.login(account);
                break;
            case ROLE_SELLER:
                account = sellerService.login(account);
                break;
            default:
                return Result.error("400", "角色不能为空");
        }

        return Result.success(account);
    }

    /* 注册 */
    @PostMapping("/register")
    public Result register(@RequestBody Account account) {
        /* 进行判空，若起那段有少发的内容则告诉前端，并不执行操作 */
        // 判断用户名和昵称和密码是否为空
        if (StrUtil.isEmpty(account.getNickname()) || StrUtil.isEmpty(account.getUsername())
                || StrUtil.isEmpty(account.getPassword())) {
            return Result.error("605", "用户名、昵称或密码不能为空");
        }

        switch (account.getRole()) {
            case ROLE_USER:
                userService.register(account);
                break;
            case ROLE_ADMIN:
                adminService.register(account);
                break;
            case ROLE_SELLER:
                sellerService.register(account);
                break;
            default:
                return Result.error("400", "角色不能为空");
        }
        return Result.success();
    }

    /* 修改密码 */
    @PostMapping("/password")
    public Result updatePassword(@RequestBody Account account) {
        if (StrUtil.isEmpty(account.getPassword()) || StrUtil.isBlank(account.getNewPassword())) {
            return Result.error(Constants.CODE_400, "参数错误");
        }
        Account one = TokenUtils.getCurrentUser();
        account.setUsername(one.getUsername());

        switch (one.getRole()) {
            case ROLE_USER:
                userService.updatePassword(account);
                break;
            case ROLE_ADMIN:
                adminService.updatePassword(account);
                break;
            case ROLE_SELLER:
                sellerService.updatePassword(account);
                break;
            default:
                return Result.error("400", "角色不能为空");
        }
        
        return Result.success();
    }

    /* 获取用户信息 */
    @GetMapping("/userInfo")
    public Result userInfo() {
        Account account = TokenUtils.getCurrentUser();

        switch (account.getRole()) {
            case ROLE_USER:
                return Result.success(userService.getById(account.getId()));
            case ROLE_ADMIN:
                return Result.success(adminService.getById(account.getId()));
            case ROLE_SELLER:
                return Result.success(sellerService.getById(account.getId()));
        }

        return Result.error(Constants.CODE_400, "获取用户信息失败");

    }

    /*
     * 文件上传接口
     * 
     * @param file 前端传递过来的文件
     */
    @PostMapping("/upload")
    public String upload(@RequestParam MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        String type = FileUtil.extName(originalFilename);

        // 定义一个文件唯一的标识码
        String fileUUID = IdUtil.fastSimpleUUID() + StrUtil.DOT + type;

        // 关键：把相对路径 ./files 基于 JVM 工作目录转为绝对路径
        // 否则 transferTo 会把它解析到 Tomcat 临时目录，导致 FileNotFoundException
        File uploadDir = Paths.get(uploadPath).toAbsolutePath().normalize().toFile();

        // 判断配置的文件目录是否存在，若不存在则创建一个新的文件目录
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // 用绝对目录 + 文件名构建目标文件
        File uploadFile = new File(uploadDir, fileUUID);

        // 文件保存到磁盘
        file.transferTo(uploadFile);

        // 返回文件名（前端拼接）
        return fileUUID;
    }

    /*
     * 文件下载接口
     * 
     * @param fileUUID 根据文件UUID找到特定文件
     */
    @GetMapping("/download/{fileUUID}")
    public void download(@PathVariable String fileUUID, HttpServletResponse response) throws IOException {
        // 根据文件的唯一标识码获取文件
        File uploadFile = new File(uploadPath + fileUUID);
        // 设置输出流的格式
        ServletOutputStream os = response.getOutputStream();
        response.addHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileUUID, "UTF-8"));
        response.setContentType("application/octet-stream");

        // 读取文件的字节流
        try {
            os.write(FileUtil.readBytes(uploadFile));
        } catch (IOException e) {
            System.err.println("文件下载失败，文件不存在");
        }
        os.flush();
        os.close();
    }
}
