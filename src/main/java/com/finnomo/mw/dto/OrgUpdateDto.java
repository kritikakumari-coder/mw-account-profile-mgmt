package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganizationDetails;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrgUpdateDto {

  @Schema(description = "This is organization code for org field")
  private Long customerId;

  @JsonIgnore
  private BORequestType requestType;

  @JsonIgnore
  private Boolean isAutoApproved;

  @JsonIgnore
  private CustomerProfile customerProfile;

  @JsonIgnore
  private OrganizationDetails orgDetails;

  @JsonIgnore
  private SaveTicketResponse saveTicketResponse;

  @Schema(description = "Check when Cr Expiry request is updated")
  private Boolean isCrExpiryResubmit;

  private String chargedOn;

  private String txnSubType;

}
