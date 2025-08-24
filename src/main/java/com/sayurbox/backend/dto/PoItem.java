package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.text.DecimalFormat;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PoItem implements Serializable {
	private static final DecimalFormat decimalFormat = new DecimalFormat("###.##");
	private String wmsPoSkuCode;
	private String skuUuid;
	private String skuNumber;
	private String skuName;
	private Long inboundDate;
	private Double initialWeight;
	private String uom;
	private Long expiryDate;
	private String supplierId;
	private String supplierName;
	private String codeGrade;
	private Double inboundQty = 0D;
	private Integer totalPack = 0;
	private String photo;
	private String category;

	public PoItem(String wmsPoSkuCode, String skuUuid, Long inboundDate,
				  Double initialWeight, String uom, Long expiryDate, String supplierId,
				  String supplierName, Double inboundQty) {
		this.wmsPoSkuCode = wmsPoSkuCode;
		this.skuUuid = skuUuid;
		this.inboundDate = inboundDate;
		this.initialWeight = initialWeight;
		this.uom = uom;
		this.expiryDate = expiryDate;
		this.supplierId = supplierId;
		this.supplierName = supplierName;
		this.inboundQty = inboundQty;
	}

	public PoItem(String wmsPoSkuCode, String skuUuid, String skuNumber, String skuName, Long inboundDate,
				  Double initialWeight, String uom, Long expiryDate, String supplierId,
				  String supplierName, String codeGrade, Double inboundQty, String photo, String category) {
		this.wmsPoSkuCode = wmsPoSkuCode;
		this.skuUuid = skuUuid;
		this.skuNumber = skuNumber;
		this.skuName = skuName;
		this.inboundDate = inboundDate;
		this.initialWeight = initialWeight;
		this.uom = uom;
		this.expiryDate = expiryDate;
		this.supplierId = supplierId;
		this.supplierName = supplierName;
		this.codeGrade = codeGrade;
		this.inboundQty = inboundQty;
		this.photo = photo;
		this.category = category;
	}

	public PoItem(String wmsPoSkuCode, String skuUuid, String skuNumber, String skuName, Long inboundDate,
				  Double initialWeight, String uom, Long expiryDate, String supplierId,
				  String supplierName, String codeGrade, Double inboundQty, String photo, String category, Integer totalPack) {
		this.wmsPoSkuCode = wmsPoSkuCode;
		this.skuUuid = skuUuid;
		this.skuNumber = skuNumber;
		this.skuName = skuName;
		this.inboundDate = inboundDate;
		this.initialWeight = initialWeight;
		this.uom = uom;
		this.expiryDate = expiryDate;
		this.supplierId = supplierId;
		this.supplierName = supplierName;
		this.codeGrade = codeGrade;
		this.inboundQty = inboundQty;
		this.photo = photo;
		this.category = category;
		this.totalPack = totalPack;
	}

	public PoItem(String wmsPoSkuCode, String skuUuid, Long inboundDate,
				  Double initialWeight, String uom, Long expiryDate, String supplierId,
				  String supplierName, String codeGrade, Double inboundQty, Integer totalPack) {
		this.wmsPoSkuCode = wmsPoSkuCode;
		this.skuUuid = skuUuid;
		this.inboundDate = inboundDate;
		this.initialWeight = initialWeight;
		this.uom = uom;
		this.expiryDate = expiryDate;
		this.supplierId = supplierId;
		this.supplierName = supplierName;
		this.codeGrade = codeGrade;
		this.inboundQty = inboundQty;
		this.totalPack = totalPack;
	}

	public String getInitialWeightUom() {
		return formatUom();
	}

	public String getInitialWeightFormatted() {
		return formatNumber(this.initialWeight);
	}

	public String getInboundQtyUom() {
		return this.inboundQty != null ? formatUom() : null;
	}

	public String getInboundQtyFormatted() {
		return this.inboundQty != null ? formatNumber(this.inboundQty) : null;
	}

	private String formatNumber(Double number) {
		if (this.uom.equalsIgnoreCase("gram")) {
			return decimalFormat.format(number / 1000);
		} else if (this.uom.equalsIgnoreCase("pack")) {
			return String.valueOf(number.intValue());
		} else {
			return decimalFormat.format(number);
		}
	}

	private String formatUom() {
		if(this.uom.equalsIgnoreCase("gram")) {
			return "kg";
		} else {
			return this.uom;
		}
	}
}
