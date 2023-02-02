package com.mdtlabs.coreplatform.common.model.dto.spice;

import com.mdtlabs.coreplatform.common.model.entity.spice.PrescriptionHistory;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class PrescriptionHistoryResponse {

	List<PrescriptionHistory> patientPrescription;
	List<Date> prescriptionHistoryDates;

}
