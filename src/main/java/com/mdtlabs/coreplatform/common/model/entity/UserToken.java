package com.mdtlabs.coreplatform.common.model.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;

import lombok.Data;

/**
 * <p>
 * User access permission for an employee is used to authorize to handle read
 * and write.
 * </p>
 * 
 * @author Prabu created on 17 Feb 2023
 */
@Data
@Entity
@Table(name = TableConstants.TABLE_USER_TOKEN)
public class UserToken extends BaseEntity implements Serializable {

   private static final long serialVersionUID = 1L;

   @Column(name = FieldConstants.USER_ID)
   private Long userId;

   @Column(name = FieldConstants.AUTH_TOKEN)
   private String authToken;

   @Column(name = FieldConstants.CLIENT)
   private String client;
   
   
}