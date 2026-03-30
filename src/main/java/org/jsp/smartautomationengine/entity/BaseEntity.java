package org.jsp.smartautomationengine.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.MappedSuperclass;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@MappedSuperclass
public class BaseEntity {
    @Column(name = "created_By")
    private String createdBy;

    @Column(name = "updated_By")
    private String updatedBy;

    @Column(name = "created_Date")
    private Date createdDate;

    @Column(name = "updated_Date")
    private Date updatedDate;
}
