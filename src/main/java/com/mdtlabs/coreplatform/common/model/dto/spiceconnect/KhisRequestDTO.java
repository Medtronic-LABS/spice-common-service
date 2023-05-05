package com.mdtlabs.coreplatform.common.model.dto.spiceconnect;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * This DTO class handles the Khis requests
 *
 * @author Jaganathan R.
 */
@Data
@AllArgsConstructor
public class KhisRequestDTO {

  private String month;
  private String year;
  private long siteId;
  private String username;
  private String password;

    public KhisRequestDTO() {

    }
}
