package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;
import java.util.Map;

import com.mdtlabs.coreplatform.common.model.entity.spice.PrescriptionHistory;

import lombok.Data;

@Data
public class PrescriptionHistoryResponse {

	private List<PrescriptionHistory> patientPrescription;
	private List<Map<String, Object>> prescriptionHistoryDates;

}
