package com.aurora.scaffold.entity;

import com.aurora.scaffold.dto.AddPermRequest;
import com.aurora.scaffold.dto.UpdatePermRequest;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Table("permission")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Permission {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String permCode;

    private String permName;

    private String module;
    private String description;


    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    //新增
    public Permission(AddPermRequest permDTO) {
        this.permCode = permDTO.getPermCode();
        this.permName = permDTO.getPermName();
        this.module = permDTO.getModule();
        this.description = permDTO.getDescription();
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }

    // 更新
    public  Permission(UpdatePermRequest updatePermDTO) {
        this.id = updatePermDTO.getId();
        this.permCode = updatePermDTO.getPermCode();
        this.permName = updatePermDTO.getPermName();
        this.module = updatePermDTO.getModule();
        this.description = updatePermDTO.getDescription();
        this.updateTime = LocalDateTime.now();
    }

}
