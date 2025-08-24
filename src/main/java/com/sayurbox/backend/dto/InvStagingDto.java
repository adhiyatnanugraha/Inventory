package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper=true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class InvStagingDto extends BaseDomainDto {
	private String wmsPoSkuCode;
	private Long invStagingJobId;
	private String warehouseSource;
	private String warehouseDestination;
	private String areaSource;
	private String areaDestination;
	private String supplierUuid;
	private String supplierName;
	private String skuUuid;
	private Double qty;
	private String uom;
	private Integer pack;
	private String codeGrade;
	private Integer ripenessLevel;
	private Date expiryDate;
	private Date inboundDate;
	private String photos;
	private String uploadPhotos;
	private Integer parentId;
	private Boolean isUnpack;
	private String status;
	private String note;
	private String reason;
	private String codeInbound;
	private String codeOutbound;
	private Boolean isEdited;
	private String skuName;
	private Integer skuNumber;
	private String wasteType;
	private Double qtyUos;
	private Double qtyPackSize;
}
