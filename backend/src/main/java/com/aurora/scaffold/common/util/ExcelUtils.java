package com.aurora.scaffold.common.util;

import com.aurora.scaffold.dto.RegisterUserRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static com.aurora.scaffold.common.util.Toolbox.getCellValueAsString;

@Slf4j
public class ExcelUtils {

    /**
     * 从Excel文件中解析用户数据
     *
     * @param file Excel文件
     * @return 用户数据列表
     */
    public static List<RegisterUserRequest> parseUsersFromExcel(MultipartFile file) throws Exception {
        List<RegisterUserRequest> userList = new ArrayList<>();

        try (InputStream inputStream = file.getInputStream()) {
            Workbook workbook = null;

            // 根据文件扩展名选择适当的Workbook实现
            if (file.getOriginalFilename() != null && file.getOriginalFilename().endsWith(".xlsx")) {
                workbook = new XSSFWorkbook(inputStream);
            } else {
                workbook = new HSSFWorkbook(inputStream);
            }

            // 获取第一个工作表
            Sheet sheet = workbook.getSheetAt(0);

            // 从第二行开始读取数据（跳过标题行）
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                RegisterUserRequest userDTO = new RegisterUserRequest();

                // 读取用户名（第一列）
                Cell userNameCell = row.getCell(0);
                if (userNameCell != null) {
                    userDTO.setUserName(getCellValueAsString(userNameCell));
                }

                // 读取密码（第二列）
                Cell passwordCell = row.getCell(1);
                if (passwordCell != null) {
                    userDTO.setPassWord(getCellValueAsString(passwordCell));
                }

                // 读取邮箱（第三列）
                Cell emailCell = row.getCell(2);
                if (emailCell != null) {
                    userDTO.setEmail(getCellValueAsString(emailCell));
                }

                // 读取手机号（第四列）
                Cell phoneCell = row.getCell(3);
                if (phoneCell != null) {
                    userDTO.setPhone(getCellValueAsString(phoneCell));
                }

                // 只有当用户名、密码、邮箱和手机号都不为空时才添加到列表中
                if (userDTO.getUserName() != null && !userDTO.getUserName().isEmpty() &&
                        userDTO.getPassWord() != null && !userDTO.getPassWord().isEmpty() &&
                        userDTO.getEmail() != null && !userDTO.getEmail().isEmpty() &&
                        userDTO.getPhone() != null && !userDTO.getPhone().isEmpty()) {
                    userList.add(userDTO);
                }
            }
        }

        return userList;
    }


}
