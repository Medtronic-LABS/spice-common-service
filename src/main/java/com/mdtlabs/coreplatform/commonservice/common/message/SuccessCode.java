package com.mdtlabs.coreplatform.commonservice.common.message;

/**
 * <p>
 * Success code to fetch message from property. Property
 * file(application.property) present in resource folder.
 * </p>
 *
 * @author Sharveshkumar created on Apr 02, 2024
 *
 */
public enum SuccessCode {

	HEALTH_CHECK(9000),
	PRESCRIPTION_SAVE(1011);

	private int key;

	SuccessCode(int key) {
		this.key = key;
	}

	public int getKey() {
		return this.key;
	}
}
