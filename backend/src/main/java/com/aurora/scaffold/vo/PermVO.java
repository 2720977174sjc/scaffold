package com.aurora.scaffold.vo;

import com.aurora.scaffold.entity.Permission;
import lombok.Data;

import java.time.format.DateTimeFormatter;

@Data
public class PermVO {
    private Long id;

    private String permCode;

    private String permName;

    private String module;
    private String description;


    private String createTime;

    private String updateTime;

    public PermVO(Permission permission) {
        this.id = permission.getId();
        this.permCode = permission.getPermCode();
        this.permName = permission.getPermName();
        this.module = permission.getModule();
        this.description = permission.getDescription();



        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        this.createTime = permission.getCreateTime() != null ? permission.getCreateTime().format(formatter) : null;
        this.updateTime = permission.getUpdateTime() != null ? permission.getUpdateTime().format(formatter) : null;
    }
}
